package com.example.data

import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ThienCoRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : ThienCoDataSource {
    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Bạn cần đăng nhập Google để đồng bộ dữ liệu.")
        if (expectedUserId != null && uid != expectedUserId) {
            throw IllegalStateException("Phiên đăng nhập đã thay đổi.")
        }
        return uid
    }

    override fun observeProfiles(userId: String): Flow<List<BirthProfile>> = flow {
        val path = "users/$userId/profiles"
        emitAll(
            db.collection("users").document(userId).collection("profiles")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        BirthProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<BirthProfile> { it.primaryProfile }
                            .thenByDescending { it.createdAt?.seconds ?: 0L }
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override fun observeReadings(userId: String): Flow<List<SavedReading>> = flow {
        val path = "users/$userId/readings"
        emitAll(
            db.collection("users").document(userId).collection("readings")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        SavedReading::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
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
    ): Result<Unit> {
        val cleanName = displayName.trim().take(60)
        val cleanPlace = birthPlace.trim().take(80)
        var docPath = "users/$userId/profiles"
        return try {
            val uid = requireUserId(userId)
            require(cleanName.isNotEmpty()) { "Vui lòng nhập họ tên bản mệnh." }
            require(birthYear in 1900..2100) { "Năm sinh phải từ 1900 đến 2100." }
            require(birthMonth in 1..12) { "Tháng sinh không hợp lệ." }
            require(birthDay in 1..31) { "Ngày sinh không hợp lệ." }
            require(birthHourIndex in 0..11) { "Giờ sinh không hợp lệ." }
            require(birthMinute in 0..59) { "Phút sinh không hợp lệ." }

            val col = db.collection("users").document(uid).collection("profiles")
            if (existingId.isNullOrBlank()) {
                val docRef = col.document()
                docPath = docRef.path
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "birthYear" to birthYear.toLong(),
                    "birthMonth" to birthMonth.toLong(),
                    "birthDay" to birthDay.toLong(),
                    "birthHourIndex" to birthHourIndex.toLong(),
                    "birthMinute" to birthMinute.toLong(),
                    "gender" to gender.code,
                    "birthPlace" to cleanPlace,
                    "primaryProfile" to primaryProfile,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val docRef = col.document(existingId)
                docPath = docRef.path
                docRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "birthYear" to birthYear.toLong(),
                        "birthMonth" to birthMonth.toLong(),
                        "birthDay" to birthDay.toLong(),
                        "birthHourIndex" to birthHourIndex.toLong(),
                        "birthMinute" to birthMinute.toLong(),
                        "gender" to gender.code,
                        "birthPlace" to cleanPlace,
                        "primaryProfile" to primaryProfile,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (existingId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE,
                docPath
            )
            Result.failure(e)
        }
    }

    override suspend fun deleteProfile(userId: String, profileId: String): Result<Unit> {
        val docPath = "users/$userId/profiles/$profileId"
        return try {
            val uid = requireUserId(userId)
            require(profileId.isNotBlank()) { "Thiếu mã hồ sơ." }
            db.collection("users").document(uid).collection("profiles").document(profileId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun saveReading(
        userId: String,
        category: ReadingCategory,
        title: String,
        question: String,
        summary: String,
        details: String,
        symbols: List<String>
    ): Result<Unit> {
        val cleanTitle = title.trim().take(120).ifEmpty { category.labelVi }
        val cleanQuestion = question.trim().take(500)
        val cleanSummary = summary.trim().take(600).ifEmpty { cleanTitle }
        val cleanDetails = details.trim().take(12000)
        val cleanSymbols = symbols.take(12).map { it.take(80) }
        var docPath = "users/$userId/readings"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("readings").document()
            docPath = docRef.path
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "category" to category.code,
                "title" to cleanTitle,
                "summary" to cleanSummary,
                "symbols" to cleanSymbols,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanQuestion.isNotEmpty()) payload["question"] = cleanQuestion
            if (cleanDetails.isNotEmpty()) payload["details"] = cleanDetails
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun deleteReading(userId: String, readingId: String): Result<Unit> {
        val docPath = "users/$userId/readings/$readingId"
        return try {
            val uid = requireUserId(userId)
            require(readingId.isNotBlank()) { "Thiếu mã bản ghi." }
            db.collection("users").document(uid).collection("readings").document(readingId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
