package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BirthProfile
import com.example.data.GenderOption
import com.example.data.ReadingCategory
import com.example.data.SavedReading
import com.example.data.StreamUiState
import com.example.esoteric.LunarCalendarEngine
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.signOutGoogle
import com.example.ui.components.GoldTagChip
import com.example.ui.components.MysticCard
import com.example.ui.components.SectionHeading
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DimText
import com.example.ui.theme.IndigoCard
import com.example.ui.theme.IndigoOutline
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JadeEmerald
import com.example.ui.theme.MistText
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseCarnelian
import com.example.viewmodel.ThienCoViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun JournalScreen(
    viewModel: ThienCoViewModel,
    onSignedOut: () -> Unit,
    onGoogleSignInSuccess: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val currentUser = remember(viewModel.isGuestMode) {
        if (viewModel.isGuestMode) null else Firebase.auth.currentUser
    }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val profilesState by viewModel.profilesState.collectAsStateWithLifecycle()
    val readingsState by viewModel.readingsState.collectAsStateWithLifecycle()

    var showProfileDialog by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<BirthProfile?>(null) }
    var selectedCategoryFilter by remember { mutableStateOf<ReadingCategory?>(null) }
    var viewingReading by remember { mutableStateOf<SavedReading?>(null) }

    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Account Header
        item {
            MysticCard(highlight = true, modifier = Modifier.fillMaxWidth()) {
                if (viewModel.isGuestMode) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Chế độ Khách",
                                tint = AntiqueGold,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Chế độ Khách",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ChampagneGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    GoldTagChip("Đủ tính năng", JadeEmerald)
                                }
                                Text(
                                    text = "Hồ sơ & nhật ký đang lưu trên thiết bị này",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MistText
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        if (authError != null) {
                            Text(
                                text = authError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = RoseCarnelian,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        Button(
                            onClick = {
                                authError = null
                                isSigningIn = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onAuthSuccess = {
                                        isSigningIn = false
                                        onGoogleSignInSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isSigningIn = false
                                        authError = msg
                                    },
                                    onAuthCancelled = {
                                        isSigningIn = false
                                    }
                                )
                            },
                            enabled = !isSigningIn,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AntiqueGold,
                                contentColor = ObsidianVoid
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("upgrade_google_sign_in_button")
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = ObsidianVoid
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Đang kết nối Google...")
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Login,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Đăng nhập Google để đồng bộ đám mây")
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Tài khoản Google",
                            tint = AntiqueGold,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentUser?.displayName?.ifBlank { "Hữu duyên Thiên Cơ" } ?: "Hữu duyên Thiên Cơ",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = currentUser?.email ?: "Đã liên kết tài khoản Google",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = {
                                signOutGoogle(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onSignOutComplete = onSignedOut
                                )
                            },
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Đăng xuất",
                                tint = RoseCarnelian
                            )
                        }
                    }
                }
            }
        }

        // Birth Profiles Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeading(
                    title = "Hồ sơ bản mệnh",
                    subtitle = if (viewModel.isGuestMode) {
                        "Lưu cục bộ trên thiết bị (Chế độ Khách)"
                    } else {
                        "Đồng bộ bảo mật trên Cloud Firestore"
                    }
                )
                Button(
                    onClick = {
                        editingProfile = null
                        showProfileDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AntiqueGold,
                        contentColor = ObsidianVoid
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("add_profile_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Thêm")
                }
            }
        }

        when (val state = profilesState) {
            is StreamUiState.Loading -> item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = AntiqueGold, modifier = Modifier.size(28.dp))
                }
            }
            is StreamUiState.Error -> item {
                MysticCard(modifier = Modifier.fillMaxWidth()) {
                    Text(state.message, color = RoseCarnelian, style = MaterialTheme.typography.bodyMedium)
                }
            }
            is StreamUiState.Success -> {
                if (state.data.isEmpty()) {
                    item {
                        MysticCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Chưa có hồ sơ riêng. Ứng dụng đang tạm dùng lá số mặc định (15/08/1996).",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MistText
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    editingProfile = null
                                    showProfileDialog = true
                                },
                                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Tạo hồ sơ của bạn", color = ChampagneGold)
                            }
                        }
                    }
                } else {
                    items(state.data, key = { "profile_${it.id}" }) { profile ->
                        val hourLabel = LunarCalendarEngine.HOUR_RANGES.getOrElse(profile.birthHourIndex.toInt()) { "Tý" }
                        MysticCard(
                            highlight = profile.primaryProfile,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = profile.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = IvoryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (profile.primaryProfile) {
                                            Spacer(Modifier.width(8.dp))
                                            GoldTagChip("Chính", AntiqueGold)
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "${profile.birthDay}/${profile.birthMonth}/${profile.birthYear} • $hourLabel • ${GenderOption.fromCode(profile.gender).labelVi}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MistText
                                    )
                                    if (profile.birthPlace.isNotBlank()) {
                                        Text(
                                            text = "Nơi sinh: ${profile.birthPlace}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DimText
                                        )
                                    }
                                }
                                if (!profile.primaryProfile) {
                                    IconButton(
                                        onClick = {
                                            viewModel.saveBirthProfile(
                                                displayName = profile.displayName,
                                                year = profile.birthYear.toInt(),
                                                month = profile.birthMonth.toInt(),
                                                day = profile.birthDay.toInt(),
                                                hourIndex = profile.birthHourIndex.toInt(),
                                                minute = profile.birthMinute.toInt(),
                                                gender = GenderOption.fromCode(profile.gender),
                                                birthPlace = profile.birthPlace,
                                                primaryProfile = true,
                                                existingId = profile.id
                                            )
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Star,
                                            contentDescription = "Đặt làm hồ sơ chính",
                                            tint = AntiqueGold
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        editingProfile = profile
                                        showProfileDialog = true
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "Sửa hồ sơ",
                                        tint = ChampagneGold
                                    )
                                }
                                IconButton(onClick = { viewModel.deleteBirthProfile(profile.id) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Xóa hồ sơ",
                                        tint = RoseCarnelian
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Saved Readings Section
        item {
            Spacer(Modifier.height(6.dp))
            SectionHeading(
                title = "Nhật ký luận giải",
                subtitle = "Lưu trữ quẻ dịch, trải bài & lời giải từ Thầy AI"
            )
        }

        // Category Filter Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategoryFilter == null,
                    onClick = { selectedCategoryFilter = null },
                    label = { Text("Tất cả", maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AntiqueGold.copy(alpha = 0.24f),
                        selectedLabelColor = ChampagneGold,
                        containerColor = IndigoCard.copy(alpha = 0.85f),
                        labelColor = MistText
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedCategoryFilter == null,
                        selectedBorderColor = AntiqueGold,
                        borderColor = Color.White.copy(alpha = 0.14f)
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                ReadingCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategoryFilter == cat,
                        onClick = { selectedCategoryFilter = cat },
                        label = { Text(cat.labelVi, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NebulaViolet.copy(alpha = 0.25f),
                            selectedLabelColor = IvoryText,
                            containerColor = IndigoCard.copy(alpha = 0.85f),
                            labelColor = MistText
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedCategoryFilter == cat,
                            selectedBorderColor = NebulaViolet,
                            borderColor = Color.White.copy(alpha = 0.14f)
                        ),
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        when (val state = readingsState) {
            is StreamUiState.Loading -> item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = NebulaViolet, modifier = Modifier.size(28.dp))
                }
            }
            is StreamUiState.Error -> item {
                MysticCard(modifier = Modifier.fillMaxWidth()) {
                    Text(state.message, color = RoseCarnelian, style = MaterialTheme.typography.bodyMedium)
                }
            }
            is StreamUiState.Success -> {
                val filtered = if (selectedCategoryFilter == null) {
                    state.data
                } else {
                    state.data.filter { it.category == selectedCategoryFilter?.code }
                }
                if (filtered.isEmpty()) {
                    item {
                        MysticCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Chưa có bản ghi nào trong mục này. Hãy gieo quẻ, rút bài hoặc lưu lời giải từ Thầy AI để xem lại sau.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MistText
                            )
                        }
                    }
                } else {
                    items(filtered, key = { "reading_${it.id}" }) { reading ->
                        val cat = ReadingCategory.fromCode(reading.category)
                        val timeText = reading.createdAt?.toDate()?.let { dateFormatter.format(it) }.orEmpty()
                        MysticCard(
                            onClick = { viewingReading = reading },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GoldTagChip(cat.labelVi, JadeEmerald)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (timeText.isNotBlank()) {
                                        Text(
                                            text = timeText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DimText
                                        )
                                    }
                                    IconButton(onClick = { viewModel.deleteSavedReading(reading.id) }) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Xóa bản ghi",
                                            tint = RoseCarnelian,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = reading.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = reading.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryText,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (reading.symbols.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    reading.symbols.take(6).forEach { sym ->
                                        GoldTagChip(sym, AntiqueGold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showProfileDialog) {
        BirthProfileDialog(
            initial = editingProfile,
            onDismiss = { showProfileDialog = false },
            onSave = { name, year, month, day, hourIdx, minute, gender, place, primary ->
                viewModel.saveBirthProfile(
                    displayName = name,
                    year = year,
                    month = month,
                    day = day,
                    hourIndex = hourIdx,
                    minute = minute,
                    gender = gender,
                    birthPlace = place,
                    primaryProfile = primary,
                    existingId = editingProfile?.id
                )
                showProfileDialog = false
            }
        )
    }

    viewingReading?.let { reading ->
        AlertDialog(
            onDismissRequest = { viewingReading = null },
            containerColor = IndigoCard,
            titleContentColor = ChampagneGold,
            textContentColor = IvoryText,
            title = {
                Text(reading.title, style = MaterialTheme.typography.titleLarge)
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    GoldTagChip(ReadingCategory.fromCode(reading.category).labelVi, JadeEmerald)
                    if (reading.question.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Câu hỏi: ${reading.question}",
                            style = MaterialTheme.typography.labelLarge,
                            color = AntiqueGold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = reading.details.ifBlank { reading.summary },
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryText
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { viewingReading = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Đóng", color = ChampagneGold)
                }
            }
        )
    }
}

@Composable
private fun BirthProfileDialog(
    initial: BirthProfile?,
    onDismiss: () -> Unit,
    onSave: (String, Int, Int, Int, Int, Int, GenderOption, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf(initial?.displayName ?: "") }
    var dayText by remember { mutableStateOf((initial?.birthDay ?: 15L).toString()) }
    var monthText by remember { mutableStateOf((initial?.birthMonth ?: 8L).toString()) }
    var yearText by remember { mutableStateOf((initial?.birthYear ?: 1996L).toString()) }
    var hourIndex by remember { mutableIntStateOf((initial?.birthHourIndex ?: 4L).toInt()) }
    var minuteText by remember { mutableStateOf((initial?.birthMinute ?: 0L).toString()) }
    var gender by remember { mutableStateOf(GenderOption.fromCode(initial?.gender ?: "MALE")) }
    var place by remember { mutableStateOf(initial?.birthPlace ?: "Hà Nội") }
    var primary by remember { mutableStateOf(initial?.primaryProfile ?: true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AntiqueGold,
        unfocusedBorderColor = IndigoOutline,
        focusedTextColor = IvoryText,
        unfocusedTextColor = IvoryText,
        focusedLabelColor = ChampagneGold,
        unfocusedLabelColor = MistText,
        cursorColor = ChampagneGold
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = IndigoCard,
        titleContentColor = ChampagneGold,
        title = {
            Text(
                text = if (initial == null) "Thêm hồ sơ bản mệnh" else "Cập nhật hồ sơ",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    label = { Text("Họ và tên") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dayText,
                        onValueChange = { dayText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Ngày") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = monthText,
                        onValueChange = { monthText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Tháng") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = yearText,
                        onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                        label = { Text("Năm") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = fieldColors,
                        modifier = Modifier.weight(1.3f)
                    )
                }

                Text("Giờ sinh (Địa Chi)", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LunarCalendarEngine.HOUR_RANGES.forEachIndexed { idx, label ->
                        FilterChip(
                            selected = hourIndex == idx,
                            onClick = { hourIndex = idx },
                            label = { Text(label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueGold.copy(alpha = 0.25f),
                                selectedLabelColor = ChampagneGold,
                                labelColor = MistText
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minuteText,
                        onValueChange = { minuteText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Phút (0-59)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = place,
                        onValueChange = { place = it.take(80) },
                        label = { Text("Nơi sinh") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1.6f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GenderOption.entries.forEach { option ->
                        FilterChip(
                            selected = gender == option,
                            onClick = { gender = option },
                            label = { Text(option.labelVi) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NebulaViolet.copy(alpha = 0.25f),
                                selectedLabelColor = IvoryText,
                                labelColor = MistText
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Đặt làm hồ sơ chính",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryText
                    )
                    Switch(
                        checked = primary,
                        onCheckedChange = { primary = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianVoid,
                            checkedTrackColor = AntiqueGold
                        )
                    )
                }

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = RoseCarnelian
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Hủy", color = MistText)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = name.trim()
                    val y = yearText.toIntOrNull() ?: -1
                    val m = monthText.toIntOrNull() ?: -1
                    val d = dayText.toIntOrNull() ?: -1
                    val min = minuteText.toIntOrNull() ?: 0
                    when {
                        cleanName.isEmpty() -> validationError = "Vui lòng nhập họ tên bản mệnh."
                        y !in 1900..2100 -> validationError = "Năm sinh phải từ 1900 đến 2100."
                        m !in 1..12 -> validationError = "Tháng sinh phải từ 1 đến 12."
                        d !in 1..31 -> validationError = "Ngày sinh phải từ 1 đến 31."
                        min !in 0..59 -> validationError = "Phút sinh phải từ 0 đến 59."
                        else -> {
                            validationError = null
                            onSave(cleanName, y, m, d, hourIndex, min, gender, place.trim(), primary)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AntiqueGold,
                    contentColor = ObsidianVoid
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_profile_button")
            ) {
                Text("Lưu hồ sơ")
            }
        }
    )
}
