package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BirthProfile
import com.example.data.GenderOption
import com.example.data.LifeDomain
import com.example.data.OracleAiService
import com.example.data.ReadingCategory
import com.example.data.SavedReading
import com.example.data.StreamUiState
import com.example.data.ThienCoDataSource
import com.example.esoteric.AstrologyNumerologyEngine
import com.example.esoteric.DrawnRune
import com.example.esoteric.DrawnTarotCard
import com.example.esoteric.EasternSystemsEngine
import com.example.esoteric.IChingCastResult
import com.example.esoteric.IChingEngine
import com.example.esoteric.LenormandCard
import com.example.esoteric.LunarCalendarEngine
import com.example.esoteric.LunarDateInfo
import com.example.esoteric.PlayingCardOracle
import com.example.esoteric.TarotDeck
import com.example.esoteric.TuViEngine
import com.example.esoteric.WesternSystemsEngine
import com.example.esoteric.XamStick
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

private const val TAG = "ThienCoVM"

data class OracleChatMessage(
    val id: Long,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

sealed interface OracleAiState {
    data object Idle : OracleAiState
    data object Loading : OracleAiState
    data class Error(val message: String) : OracleAiState
}

enum class AppTab(val route: String, val label: String) {
    HOME("home", "Thiên Bàn"),
    CHARTS("charts", "Lá Số"),
    DIVINATION("divination", "Bói Toán"),
    ORACLE("oracle", "Thầy AI"),
    JOURNAL("journal", "Nhật Ký")
}

class ThienCoViewModel(
    private val repository: ThienCoDataSource,
    val currentUserId: String,
    val isGuestMode: Boolean = false,
    private val oracleAi: OracleAiService = OracleAiService()
) : ViewModel() {

    val todaySolar: Triple<Int, Int, Int> = Calendar.getInstance().let {
        Triple(it.get(Calendar.DAY_OF_MONTH), it.get(Calendar.MONTH) + 1, it.get(Calendar.YEAR))
    }

    val todayLunar: LunarDateInfo = LunarCalendarEngine.calculateLunarInfo(
        solarDay = todaySolar.first,
        solarMonth = todaySolar.second,
        solarYear = todaySolar.third,
        hourBranchIndex = (Calendar.getInstance().get(Calendar.HOUR_OF_DAY) + 1) / 2 % 12
    )

    val dailyTarotCard = TarotDeck.cardOfTheDay(todayLunar.julianDay)

    // Fallback default profile before user creates one in Firestore
    val defaultProfile = BirthProfile(
        userId = currentUserId,
        displayName = "Bản Mệnh",
        birthYear = 1996L,
        birthMonth = 8L,
        birthDay = 15L,
        birthHourIndex = 4L,
        birthMinute = 30L,
        gender = GenderOption.MALE.code,
        birthPlace = "Hà Nội",
        primaryProfile = true
    )

    // Real-time Firestore Streams with two-tier CancellationException unwrapping
    val profilesState: StateFlow<StreamUiState<List<BirthProfile>>> = repository.observeProfiles(currentUserId)
        .map<List<BirthProfile>, StreamUiState<List<BirthProfile>>> { StreamUiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(StreamUiState.Error((fsError ?: error).localizedMessage ?: "Không thể tải hồ sơ bản mệnh."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), StreamUiState.Loading)

    val readingsState: StateFlow<StreamUiState<List<SavedReading>>> = repository.observeReadings(currentUserId)
        .map<List<SavedReading>, StreamUiState<List<SavedReading>>> { StreamUiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(StreamUiState.Error((fsError ?: error).localizedMessage ?: "Không thể tải nhật ký luận giải."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), StreamUiState.Loading)

    // Global navigation / sub-tab / domain state
    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _selectedDomain = MutableStateFlow(LifeDomain.GENERAL)
    val selectedDomain: StateFlow<LifeDomain> = _selectedDomain.asStateFlow()

    private val _chartsSubTab = MutableStateFlow(0) // 0=TuVi, 1=BatTu, 2=ChiemTinh, 3=ThanSo, 4=PhongThuy/CanXuong, 5=HopTuoi, 6=HumanDesign
    val chartsSubTab: StateFlow<Int> = _chartsSubTab.asStateFlow()

    private val _divinationSubTab = MutableStateFlow(0) // 0=Tarot, 1=Lenormand, 2=BaiTay, 3=KinhDich, 4=XinXam, 5=Runes, 6=SoMo
    val divinationSubTab: StateFlow<Int> = _divinationSubTab.asStateFlow()

    // Divination session results
    private val _tarotSpread = MutableStateFlow<List<DrawnTarotCard>>(emptyList())
    val tarotSpread: StateFlow<List<DrawnTarotCard>> = _tarotSpread.asStateFlow()

    private val _revealedTarotIndices = MutableStateFlow<Set<Int>>(emptySet())
    val revealedTarotIndices: StateFlow<Set<Int>> = _revealedTarotIndices.asStateFlow()

    private val _ichingCast = MutableStateFlow<IChingCastResult?>(null)
    val ichingCast: StateFlow<IChingCastResult?> = _ichingCast.asStateFlow()

    private val _ichingBuildingLines = MutableStateFlow<List<Int>>(emptyList())
    val ichingBuildingLines: StateFlow<List<Int>> = _ichingBuildingLines.asStateFlow()

    private val _drawnRunes = MutableStateFlow<List<DrawnRune>>(emptyList())
    val drawnRunes: StateFlow<List<DrawnRune>> = _drawnRunes.asStateFlow()

    private val _lenormandSpread = MutableStateFlow<List<LenormandCard>>(emptyList())
    val lenormandSpread: StateFlow<List<LenormandCard>> = _lenormandSpread.asStateFlow()

    private val _playingCardsSpread = MutableStateFlow<List<PlayingCardOracle>>(emptyList())
    val playingCardsSpread: StateFlow<List<PlayingCardOracle>> = _playingCardsSpread.asStateFlow()

    private val _drawnXam = MutableStateFlow<XamStick?>(null)
    val drawnXam: StateFlow<XamStick?> = _drawnXam.asStateFlow()

    // Toast / feedback banner
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    // Oracle AI Chat State
    private val aiHistory = mutableListOf<Content>()
    private var nextMsgId = 2L
    private val _chatMessages = MutableStateFlow(
        listOf(
            OracleChatMessage(
                id = 1L,
                isUser = false,
                text = "Kính chào bạn hữu hữu duyên đến với **Thiên Cơ**. Tôi có thể luận giải đa môn Đông – Tây (Tử Vi, Bát Tự, Chiêm Tinh, La Hầu – Tiền Kiếp, Tarot, Lenormand, Kinh Dịch, Xin Xăm, Runes, Giấc Mơ & Nhân Tướng). Chọn lĩnh vực bạn quan tâm hoặc gửi câu hỏi ngay bên dưới."
            )
        )
    )
    val chatMessages: StateFlow<List<OracleChatMessage>> = _chatMessages.asStateFlow()

    private val _oracleAiState = MutableStateFlow<OracleAiState>(OracleAiState.Idle)
    val oracleAiState: StateFlow<OracleAiState> = _oracleAiState.asStateFlow()

    fun selectTab(tab: AppTab) { _selectedTab.value = tab }
    fun selectDomain(domain: LifeDomain) { _selectedDomain.value = domain }
    fun openChartSection(index: Int) {
        _chartsSubTab.value = index
        _selectedTab.value = AppTab.CHARTS
    }
    fun openDivinationSection(index: Int) {
        _divinationSubTab.value = index
        _selectedTab.value = AppTab.DIVINATION
    }
    fun setChartsSubTab(index: Int) { _chartsSubTab.value = index }
    fun setDivinationSubTab(index: Int) { _divinationSubTab.value = index }
    fun clearStatusMessage() { _statusMessage.value = null }

    fun activeProfile(): BirthProfile {
        val state = profilesState.value
        return if (state is StreamUiState.Success && state.data.isNotEmpty()) {
            state.data.firstOrNull { it.primaryProfile } ?: state.data.first()
        } else {
            defaultProfile
        }
    }

    // Divination actions
    fun drawTarot(count: Int) {
        _tarotSpread.value = TarotDeck.drawSpread(count)
        _revealedTarotIndices.value = emptySet()
    }
    fun revealTarotIndex(index: Int) {
        _revealedTarotIndices.value = _revealedTarotIndices.value + index
    }
    fun revealAllTarot() {
        _revealedTarotIndices.value = _tarotSpread.value.indices.toSet()
    }

    fun tossOneIChingLine() {
        val current = _ichingBuildingLines.value
        if (current.size >= 6) {
            _ichingBuildingLines.value = emptyList()
            _ichingCast.value = null
        }
        val next = _ichingBuildingLines.value + IChingEngine.tossThreeCoins()
        _ichingBuildingLines.value = next
        if (next.size == 6) {
            _ichingCast.value = IChingEngine.buildResult(next)
        }
    }
    fun castInstantIChing() {
        val result = IChingEngine.castFullHexagram()
        _ichingBuildingLines.value = result.lines
        _ichingCast.value = result
    }

    fun drawRunes(count: Int) { _drawnRunes.value = AstrologyNumerologyEngine.drawRunes(count) }
    fun drawLenormand(count: Int) { _lenormandSpread.value = WesternSystemsEngine.drawLenormand(count) }
    fun drawPlayingCards(count: Int) { _playingCardsSpread.value = WesternSystemsEngine.drawPlayingCards(count) }
    fun shakeXam() { _drawnXam.value = EasternSystemsEngine.drawXam() }

    // Firestore Mutations
    fun saveBirthProfile(
        displayName: String,
        year: Int,
        month: Int,
        day: Int,
        hourIndex: Int,
        minute: Int,
        gender: GenderOption,
        birthPlace: String,
        primaryProfile: Boolean,
        existingId: String? = null
    ) {
        viewModelScope.launch {
            val result = repository.saveProfile(
                userId = currentUserId,
                displayName = displayName,
                birthYear = year,
                birthMonth = month,
                birthDay = day,
                birthHourIndex = hourIndex,
                birthMinute = minute,
                gender = gender,
                birthPlace = birthPlace,
                primaryProfile = primaryProfile,
                existingId = existingId
            )
            _statusMessage.value = if (result.isSuccess) {
                if (isGuestMode) "Đã lưu hồ sơ trên thiết bị." else "Đã lưu hồ sơ bản mệnh lên mây."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Lưu hồ sơ thất bại."
            }
        }
    }

    fun deleteBirthProfile(profileId: String) {
        viewModelScope.launch {
            val result = repository.deleteProfile(currentUserId, profileId)
            _statusMessage.value = if (result.isSuccess) "Đã xóa hồ sơ." else "Không thể xóa hồ sơ."
        }
    }

    fun saveReadingToJournal(
        category: ReadingCategory,
        title: String,
        question: String,
        summary: String,
        details: String,
        symbols: List<String>
    ) {
        viewModelScope.launch {
            val result = repository.saveReading(
                userId = currentUserId,
                category = category,
                title = title,
                question = question,
                summary = summary,
                details = details,
                symbols = symbols
            )
            _statusMessage.value = if (result.isSuccess) {
                if (isGuestMode) "Đã lưu vào Nhật Ký trên thiết bị." else "Đã lưu vào Nhật Ký Thiên Cơ."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Lưu nhật ký thất bại."
            }
        }
    }

    fun deleteSavedReading(readingId: String) {
        viewModelScope.launch {
            val result = repository.deleteReading(currentUserId, readingId)
            _statusMessage.value = if (result.isSuccess) "Đã xóa bản ghi." else "Không thể xóa bản ghi."
        }
    }

    fun buildActiveContextSummary(): String {
        val p = activeProfile()
        val lunar = LunarCalendarEngine.calculateLunarInfo(
            p.birthDay.toInt(), p.birthMonth.toInt(), p.birthYear.toInt(), p.birthHourIndex.toInt()
        )
        val astro = AstrologyNumerologyEngine.calculateAstrology(
            p.birthYear.toInt(), p.birthMonth.toInt(), p.birthDay.toInt(), p.birthHourIndex.toInt()
        )
        val num = AstrologyNumerologyEngine.calculateNumerology(
            p.displayName, p.birthYear.toInt(), p.birthMonth.toInt(), p.birthDay.toInt(), todaySolar.third
        )
        val tuVi = TuViEngine.calculateChart(p)
        val nodes = WesternSystemsEngine.calculateLunarNodes(
            p.birthYear.toInt(), p.birthMonth.toInt(), p.birthDay.toInt()
        )
        val batTu = EasternSystemsEngine.calculateBatTu(p)
        val fs = EasternSystemsEngine.calculateFengShui(p.birthYear.toInt(), GenderOption.fromCode(p.gender))

        return buildString {
            appendLine("[Hồ sơ bản mệnh đang chọn]")
            appendLine("- Họ tên: ${p.displayName}, Giới tính: ${GenderOption.fromCode(p.gender).labelVi}")
            appendLine("- Dương lịch: ${p.birthDay}/${p.birthMonth}/${p.birthYear} (${LunarCalendarEngine.HOUR_RANGES.getOrElse(p.birthHourIndex.toInt()) { "Tý" }})")
            appendLine("- Âm lịch: ${lunar.lunarDisplay} | Can Chi: ${lunar.yearCanChi} / ${lunar.monthCanChi} / ${lunar.dayCanChi} / ${lunar.hourCanChi} | Nạp âm: ${lunar.napAm}")
            appendLine("- Tử Vi: ${tuVi.cucName}, Mệnh tại ${LunarCalendarEngine.CHI[tuVi.menhBranchIndex]}, Mệnh chủ ${tuVi.menhChu}")
            appendLine("- Bát Tự: Nhật chủ ${batTu.dayMaster} (${batTu.dayMasterElement}), Dụng thần: ${batTu.weakestElement}")
            appendLine("- Bát Trạch: ${fs.cungPhi} (${fs.group})")
            appendLine("- Chiêm Tinh: Mặt Trời ${astro.sunSign.nameVi}, Mặt Trăng ${astro.moonSign.nameVi}, Mọc ${astro.risingSign.nameVi}")
            appendLine("- La Hầu (Tương lai): ${nodes.northNode.nameVi} | Kế Đuôi (Tiền kiếp): ${nodes.southNode.nameVi}")
            appendLine("- Thần Số Học: Đường đời ${num.lifePath}, Sứ mệnh ${num.expression}, Năm cá nhân ${num.personalYear}, Nợ nghiệp ${num.karmicDebts.ifEmpty { listOf("Không") }}")
            appendLine("- Lĩnh vực quan tâm hiện tại: ${_selectedDomain.value.labelVi}")
        }
    }

    fun askOracleWithContext(prompt: String) {
        _selectedTab.value = AppTab.ORACLE
        sendOracleMessage(prompt)
    }

    fun sendOracleMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _oracleAiState.value is OracleAiState.Loading) return

        val userMsgId = nextMsgId++
        val aiMsgId = nextMsgId++
        _chatMessages.value = _chatMessages.value +
            OracleChatMessage(id = userMsgId, isUser = true, text = trimmed) +
            OracleChatMessage(id = aiMsgId, isUser = false, text = "", isStreaming = true)

        _oracleAiState.value = OracleAiState.Loading

        val contextualPrompt = "${buildActiveContextSummary()}\n[Câu hỏi / Yêu cầu]\n$trimmed"

        viewModelScope.launch {
            try {
                val reply = oracleAi.streamReading(
                    history = aiHistory.toList(),
                    userPrompt = contextualPrompt,
                    onChunk = { accumulated ->
                        _chatMessages.value = _chatMessages.value.map { msg ->
                            if (msg.id == aiMsgId) msg.copy(text = accumulated, isStreaming = true) else msg
                        }
                    }
                )
                if (reply.isNotBlank()) {
                    aiHistory.add(content("user") { text(trimmed) })
                    aiHistory.add(content("model") { text(reply) })
                    _chatMessages.value = _chatMessages.value.map { msg ->
                        if (msg.id == aiMsgId) msg.copy(text = reply, isStreaming = false) else msg
                    }
                    _oracleAiState.value = OracleAiState.Idle
                } else {
                    _chatMessages.value = _chatMessages.value.filterNot { it.id == aiMsgId }
                    _oracleAiState.value = OracleAiState.Error("Hệ thống AI trả về phản hồi trống. Vui lòng thử lại.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Oracle AI timed out", e)
                _chatMessages.value = _chatMessages.value.filterNot { it.id == aiMsgId }
                _oracleAiState.value = OracleAiState.Error("Kết nối AI hết thời gian chờ. Vui lòng thử lại.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Oracle AI failed", e)
                _chatMessages.value = _chatMessages.value.filterNot { it.id == aiMsgId }
                _oracleAiState.value = OracleAiState.Error(e.localizedMessage ?: "Không thể kết nối Thầy AI lúc này.")
            }
        }
    }
}
