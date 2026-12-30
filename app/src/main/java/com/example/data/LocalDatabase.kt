package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Date

private const val SYMBOL_DELIMITER = "\u001F"

@Entity(tableName = "guest_profiles")
data class GuestProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val displayName: String,
    val birthYear: Long,
    val birthMonth: Long,
    val birthDay: Long,
    val birthHourIndex: Long,
    val birthMinute: Long,
    val gender: String,
    val birthPlace: String,
    val primaryProfile: Boolean,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "guest_readings")
data class GuestReadingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val category: String,
    val title: String,
    val question: String,
    val summary: String,
    val details: String,
    val symbolsEncoded: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Dao
interface GuestDao {
    @Query("SELECT * FROM guest_profiles ORDER BY primaryProfile DESC, createdAtMillis DESC")
    fun observeProfiles(): Flow<List<GuestProfileEntity>>

    @Query("SELECT * FROM guest_readings ORDER BY createdAtMillis DESC")
    fun observeReadings(): Flow<List<GuestReadingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: GuestProfileEntity): Long

    @Query("DELETE FROM guest_profiles WHERE id = :id")
    suspend fun deleteProfileById(id: Long)

    @Query("UPDATE guest_profiles SET primaryProfile = 0 WHERE id != :keepId")
    suspend fun clearOtherPrimaryFlags(keepId: Long)

    @Query("DELETE FROM guest_profiles")
    suspend fun clearAllProfiles()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReading(reading: GuestReadingEntity): Long

    @Query("DELETE FROM guest_readings WHERE id = :id")
    suspend fun deleteReadingById(id: Long)

    @Query("DELETE FROM guest_readings")
    suspend fun clearAllReadings()
}

@Database(
    entities = [GuestProfileEntity::class, GuestReadingEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ThienCoLocalDatabase : RoomDatabase() {
    abstract fun guestDao(): GuestDao

    companion object {
        @Volatile
        private var instance: ThienCoLocalDatabase? = null

        fun getInstance(context: Context): ThienCoLocalDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ThienCoLocalDatabase::class.java,
                    "thien_co_guest.db"
                ).build().also { instance = it }
            }
        }
    }
}

class LocalThienCoRepository(
    private val dao: GuestDao
) : ThienCoDataSource {

    override fun observeProfiles(userId: String): Flow<List<BirthProfile>> {
        return dao.observeProfiles().map { rows ->
            rows.map { row ->
                BirthProfile(
                    id = row.id.toString(),
                    userId = GUEST_USER_ID,
                    displayName = row.displayName,
                    birthYear = row.birthYear,
                    birthMonth = row.birthMonth,
                    birthDay = row.birthDay,
                    birthHourIndex = row.birthHourIndex,
                    birthMinute = row.birthMinute,
                    gender = row.gender,
                    birthPlace = row.birthPlace,
                    primaryProfile = row.primaryProfile,
                    createdAt = Timestamp(Date(row.createdAtMillis)),
                    updatedAt = Timestamp(Date(row.updatedAtMillis))
                )
            }
        }
    }

    override fun observeReadings(userId: String): Flow<List<SavedReading>> {
        return dao.observeReadings().map { rows ->
            rows.map { row ->
                SavedReading(
                    id = row.id.toString(),
                    userId = GUEST_USER_ID,
                    category = row.category,
                    title = row.title,
                    question = row.question,
                    summary = row.summary,
                    details = row.details,
                    symbols = row.symbolsEncoded
                        .takeIf { it.isNotEmpty() }
                        ?.split(SYMBOL_DELIMITER)
                        .orEmpty(),
                    createdAt = Timestamp(Date(row.createdAtMillis)),
                    updatedAt = Timestamp(Date(row.updatedAtMillis))
                )
            }
        }
    }

    override suspend fun saveProfile(
        userId: String,
        displayName: String,
        birthYear: Int,
        birthMonth: Int,
        birthDay: Int,
        birthHourIndex: Int,
        birthMinute: Int,
        gender: GenderOption,
        birthPlace: String,
        primaryProfile: Boolean,
        existingId: String?
    ): Result<Unit> = runCatching {
        val cleanName = displayName.trim().take(60)
        val cleanPlace = birthPlace.trim().take(80)
        require(cleanName.isNotEmpty()) { "Vui lòng nhập họ tên bản mệnh." }
        require(birthYear in 1900..2100) { "Năm sinh phải từ 1900 đến 2100." }
        require(birthMonth in 1..12) { "Tháng sinh không hợp lệ." }
        require(birthDay in 1..31) { "Ngày sinh không hợp lệ." }
        require(birthHourIndex in 0..11) { "Giờ sinh không hợp lệ." }
        require(birthMinute in 0..59) { "Phút sinh không hợp lệ." }

        val now = System.currentTimeMillis()
        val existingLongId = existingId?.toLongOrNull() ?: 0L
        val insertedId = dao.insertProfile(
            GuestProfileEntity(
                id = existingLongId,
                displayName = cleanName,
                birthYear = birthYear.toLong(),
                birthMonth = birthMonth.toLong(),
                birthDay = birthDay.toLong(),
                birthHourIndex = birthHourIndex.toLong(),
                birthMinute = birthMinute.toLong(),
                gender = gender.code,
                birthPlace = cleanPlace,
                primaryProfile = primaryProfile,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
        if (primaryProfile) {
            dao.clearOtherPrimaryFlags(keepId = insertedId)
        }
    }

    override suspend fun deleteProfile(userId: String, profileId: String): Result<Unit> = runCatching {
        val id = profileId.toLongOrNull() ?: error("Mã hồ sơ không hợp lệ.")
        dao.deleteProfileById(id)
    }

    override suspend fun saveReading(
        userId: String,
        category: ReadingCategory,
        title: String,
        question: String,
        summary: String,
        details: String,
        symbols: List<String>
    ): Result<Unit> = runCatching {
        val cleanTitle = title.trim().take(120).ifEmpty { category.labelVi }
        val cleanQuestion = question.trim().take(500)
        val cleanSummary = summary.trim().take(600).ifEmpty { cleanTitle }
        val cleanDetails = details.trim().take(12000)
        val cleanSymbols = symbols.take(12).map { it.take(80) }
        val now = System.currentTimeMillis()
        dao.insertReading(
            GuestReadingEntity(
                category = category.code,
                title = cleanTitle,
                question = cleanQuestion,
                summary = cleanSummary,
                details = cleanDetails,
                symbolsEncoded = cleanSymbols.joinToString(SYMBOL_DELIMITER),
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
    }

    override suspend fun deleteReading(userId: String, readingId: String): Result<Unit> = runCatching {
        val id = readingId.toLongOrNull() ?: error("Mã bản ghi không hợp lệ.")
        dao.deleteReadingById(id)
    }

    suspend fun migrateAllToCloud(cloudRepo: ThienCoDataSource, userId: String): Int {
        var migratedCount = 0
        val localProfiles = dao.observeProfiles().first()
        var allProfilesSucceeded = true
        for (p in localProfiles) {
            val res = cloudRepo.saveProfile(
                userId = userId,
                displayName = p.displayName,
                birthYear = p.birthYear.toInt(),
                birthMonth = p.birthMonth.toInt(),
                birthDay = p.birthDay.toInt(),
                birthHourIndex = p.birthHourIndex.toInt(),
                birthMinute = p.birthMinute.toInt(),
                gender = GenderOption.fromCode(p.gender),
                birthPlace = p.birthPlace,
                primaryProfile = p.primaryProfile
            )
            if (res.isSuccess) migratedCount++ else allProfilesSucceeded = false
        }
        if (allProfilesSucceeded && localProfiles.isNotEmpty()) {
            dao.clearAllProfiles()
        }

        val localReadings = dao.observeReadings().first()
        var allReadingsSucceeded = true
        for (r in localReadings) {
            val symbols = r.symbolsEncoded
                .takeIf { it.isNotEmpty() }
                ?.split(SYMBOL_DELIMITER)
                .orEmpty()
            val res = cloudRepo.saveReading(
                userId = userId,
                category = ReadingCategory.fromCode(r.category),
                title = r.title,
                question = r.question,
                summary = r.summary,
                details = r.details,
                symbols = symbols
            )
            if (res.isSuccess) migratedCount++ else allReadingsSucceeded = false
        }
        if (allReadingsSucceeded && localReadings.isNotEmpty()) {
            dao.clearAllReadings()
        }
        return migratedCount
    }
}
