package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.LifeDomain
import com.example.data.ReadingCategory
import com.example.ui.components.DomainSelectorRow
import com.example.ui.components.GoldTagChip
import com.example.ui.components.LocalArtworkImage
import com.example.ui.components.MysticCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DimText
import com.example.ui.theme.IndigoCard
import com.example.ui.theme.IndigoCardElevated
import com.example.ui.theme.IndigoOutline
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MistText
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseCarnelian
import com.example.ui.theme.RoseContainer
import com.example.viewmodel.OracleAiState
import com.example.viewmodel.OracleChatMessage
import com.example.viewmodel.ThienCoViewModel

private data class QuickPromptItem(
    val label: String,
    val prompt: String
)

private fun quickPromptsFor(domain: LifeDomain): List<QuickPromptItem> = listOf(
    QuickPromptItem(
        label = "Tổng luận Đông – Tây",
        prompt = "Hãy kết hợp Tử Vi, Bát Tự, Chiêm Tinh và Thần Số Học để tổng luận về lĩnh vực \"${domain.labelVi}\" của tôi."
    ),
    QuickPromptItem(
        label = "Soi chiếu tiền kiếp",
        prompt = "Dựa vào La Hầu – Kế Đuôi và chỉ số Nợ Nghiệp, hãy phân tích bài học quá khứ, tiền kiếp và hướng chuyển hóa hiện tại."
    ),
    QuickPromptItem(
        label = "Dự báo 3 tháng tới",
        prompt = "Hãy dự báo vận trình 3 tháng tới của tôi về ${domain.labelVi}, nêu rõ cơ hội, lưu ý và lời khuyên hành động."
    ),
    QuickPromptItem(
        label = "Nhân tướng & Chỉ tay",
        prompt = "Hướng dẫn tôi mô tả đường chỉ tay (Sinh đạo, Trí đạo, Tâm đạo) và nét khuôn mặt chính để thầy luận giải nhân tướng."
    )
)

@Composable
fun OracleAiScreen(viewModel: ThienCoViewModel) {
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val aiState by viewModel.oracleAiState.collectAsStateWithLifecycle()
    val selectedDomain by viewModel.selectedDomain.collectAsStateWithLifecycle()
    val activeProfile = viewModel.activeProfile()

    var inputText by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()
    val isLoading = aiState is OracleAiState.Loading

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Header Card
        MysticCard(
            highlight = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(AntiqueGold.copy(alpha = 0.3f), NebulaViolet.copy(alpha = 0.3f)))
                        )
                ) {
                    LocalArtworkImage(
                        resId = R.drawable.img_oracle_spirit,
                        contentDescription = "Chân dung Thầy AI Thiên Cơ",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Thầy AI Thiên Cơ",
                        style = MaterialTheme.typography.titleLarge,
                        color = ChampagneGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Đang xét lá số: ${activeProfile.displayName} • ${activeProfile.birthDay}/${activeProfile.birthMonth}/${activeProfile.birthYear}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                GoldTagChip(
                    text = if (isLoading) "Đang luận" else "Trực tuyến",
                    accent = if (isLoading) NebulaViolet else AntiqueGold
                )
            }
        }

        // Domain Selector
        DomainSelectorRow(
            selected = selectedDomain,
            onSelect = viewModel::selectDomain,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(6.dp))

        // Quick Prompts Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickPromptsFor(selectedDomain).forEach { item ->
                SuggestionChip(
                    onClick = { viewModel.sendOracleMessage(item.prompt) },
                    enabled = !isLoading,
                    label = {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = AntiqueGold
                        )
                    },
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = IndigoCard.copy(alpha = 0.9f),
                        labelColor = IvoryText
                    ),
                    border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.35f)),
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        // Error Banner
        AnimatedVisibility(visible = aiState is OracleAiState.Error) {
            val errMsg = (aiState as? OracleAiState.Error)?.message.orEmpty()
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(14.dp),
                color = RoseContainer.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, RoseCarnelian.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = "Lỗi kết nối AI",
                        tint = RoseCarnelian,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = errMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Chat List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                OracleMessageBubble(
                    message = msg,
                    onSaveReading = {
                        viewModel.saveReadingToJournal(
                            category = ReadingCategory.ORACLE_AI,
                            title = "Luận giải AI – ${selectedDomain.shortVi}",
                            question = "Hội thoại cùng Thầy AI Thiên Cơ (${activeProfile.displayName})",
                            summary = msg.text.replace("**", "").take(220),
                            details = msg.text,
                            symbols = listOf(selectedDomain.shortVi, "Đông – Tây", "Gemini AI")
                        )
                    }
                )
            }
        }

        // Input Composer
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = ObsidianVoid.copy(alpha = 0.94f),
            border = BorderStroke(0.6.dp, IndigoOutline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = "Hỏi về vận mệnh, tiền kiếp, lá số...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DimText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("oracle_input_field"),
                    maxLines = 4,
                    shape = RoundedCornerShape(22.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (inputText.isNotBlank() && !isLoading) {
                                viewModel.sendOracleMessage(inputText)
                                inputText = ""
                            }
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AntiqueGold,
                        unfocusedBorderColor = IndigoOutline,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText,
                        cursorColor = ChampagneGold,
                        focusedContainerColor = IndigoCard,
                        unfocusedContainerColor = IndigoCard.copy(alpha = 0.8f)
                    )
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (inputText.isNotBlank() && !isLoading) {
                            viewModel.sendOracleMessage(inputText)
                            inputText = ""
                        }
                    },
                    enabled = inputText.isNotBlank() && !isLoading,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = AntiqueGold,
                        contentColor = ObsidianVoid,
                        disabledContainerColor = IndigoCardElevated,
                        disabledContentColor = DimText
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("oracle_send_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = ChampagneGold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Gửi câu hỏi cho Thầy AI"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OracleMessageBubble(
    message: OracleChatMessage,
    onSaveReading: () -> Unit
) {
    val alignment = if (message.isUser) Alignment.End else Alignment.Start
    val bubbleShape = if (message.isUser) {
        RoundedCornerShape(18.dp, 4.dp, 18.dp, 18.dp)
    } else {
        RoundedCornerShape(4.dp, 18.dp, 18.dp, 18.dp)
    }
    val formattedText = remember(message.text) { formatBoldMarkdown(message.text) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start,
            modifier = Modifier.widthIn(max = 360.dp)
        ) {
            if (!message.isUser) {
                LocalArtworkImage(
                    resId = R.drawable.img_oracle_spirit,
                    contentDescription = "Biểu tượng Thầy AI",
                    modifier = Modifier
                        .padding(top = 2.dp, end = 8.dp)
                        .size(30.dp)
                        .clip(CircleShape)
                )
            }
            Surface(
                shape = bubbleShape,
                color = if (message.isUser) {
                    AntiqueGold.copy(alpha = 0.2f)
                } else {
                    IndigoCard.copy(alpha = 0.94f)
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (message.isUser) {
                        AntiqueGold.copy(alpha = 0.65f)
                    } else {
                        NebulaViolet.copy(alpha = 0.35f)
                    }
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    if (message.text.isEmpty() && message.isStreaming) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = ChampagneGold
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Đang gieo quẻ & quán chiếu thiên cơ...",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneGold
                            )
                        }
                    } else {
                        Text(
                            text = formattedText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryText
                        )
                    }
                    if (!message.isUser && !message.isStreaming && message.text.length > 60 && message.id != 1L) {
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = onSaveReading,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BookmarkAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = AntiqueGold
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Lưu nhật ký",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChampagneGold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatBoldMarkdown(raw: String): AnnotatedString {
    return buildAnnotatedString {
        var idx = 0
        while (idx < raw.length) {
            val start = raw.indexOf("**", idx)
            if (start == -1) {
                append(raw.substring(idx))
                break
            }
            val end = raw.indexOf("**", start + 2)
            if (end == -1) {
                append(raw.substring(idx))
                break
            }
            append(raw.substring(idx, start))
            pushStyle(SpanStyle(fontWeight = FontWeight.Bold, color = ChampagneGold))
            append(raw.substring(start + 2, end))
            pop()
            idx = end + 2
        }
    }
}
