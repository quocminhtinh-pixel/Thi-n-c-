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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LifeDomain
import com.example.data.ReadingCategory
import com.example.ui.components.DomainSelectorRow
import com.example.ui.components.GoldTagChip
import com.example.ui.components.MysticCard
import com.example.ui.components.SectionHeading
import com.example.ui.components.TarotFlipCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DimText
import com.example.ui.theme.IndigoCard
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JadeEmerald
import com.example.ui.theme.MistText
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseCarnelian
import com.example.viewmodel.ThienCoViewModel

private val DIVINATION_TABS = listOf(
    "Tarot 78 lá",
    "Lenormand",
    "Bài Tây 52",
    "Kinh Dịch",
    "Xin Xăm",
    "Runes",
    "Sổ Mơ"
)

@Composable
fun DivinationScreen(viewModel: ThienCoViewModel) {
    val subTab by viewModel.divinationSubTab.collectAsStateWithLifecycle()
    val domain by viewModel.selectedDomain.collectAsStateWithLifecycle()
    var question by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeading(
                title = "Bói Toán & Tiên Đoán",
                subtitle = "Chọn phương thức Đông – Tây và lĩnh vực bạn muốn soi chiếu"
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DIVINATION_TABS.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = subTab == idx,
                        onClick = { viewModel.setDivinationSubTab(idx) },
                        label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelLarge) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AntiqueGold.copy(alpha = 0.24f),
                            selectedLabelColor = ChampagneGold,
                            containerColor = IndigoCard,
                            labelColor = MistText
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = subTab == idx,
                            selectedBorderColor = AntiqueGold,
                            borderColor = Color.White.copy(alpha = 0.12f)
                        ),
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            DomainSelectorRow(selected = domain, onSelect = viewModel::selectDomain)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = question,
                onValueChange = { if (it.length <= 250) question = it },
                label = { Text("Câu hỏi của bạn (tùy chọn)") },
                placeholder = { Text("Ví dụ: 3 tháng tới công việc hay tình duyên ra sao?") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AntiqueGold,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                    focusedTextColor = IvoryText,
                    unfocusedTextColor = IvoryText,
                    focusedLabelColor = ChampagneGold,
                    unfocusedLabelColor = DimText
                ),
                modifier = Modifier.fillMaxWidth().testTag("divination_question_input")
            )
        }

        item {
            when (subTab) {
                0 -> TarotTabSection(question, domain, viewModel)
                1 -> LenormandTabSection(question, domain, viewModel)
                2 -> PlayingCardsTabSection(question, domain, viewModel)
                3 -> IChingTabSection(question, domain, viewModel)
                4 -> XamTabSection(question, domain, viewModel)
                5 -> RunesTabSection(question, domain, viewModel)
                else -> DreamTabSection(domain, viewModel)
            }
        }
    }
}

@Composable
private fun TarotTabSection(question: String, domain: LifeDomain, viewModel: ThienCoViewModel) {
    val spread by viewModel.tarotSpread.collectAsStateWithLifecycle()
    val revealed by viewModel.revealedTarotIndices.collectAsStateWithLifecycle()
    var spreadSize by remember { mutableIntStateOf(3) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MysticCard(modifier = Modifier.fillMaxWidth()) {
            Text("Chọn kiểu trải bài Tarot (78 lá Rider–Waite–Smith)", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1 to "1 Lá", 3 to "3 Lá (Q-H-T)", 5 to "5 Lá Sâu").forEach { (sz, lbl) ->
                    FilterChip(
                        selected = spreadSize == sz,
                        onClick = { spreadSize = sz },
                        label = { Text(lbl) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { viewModel.drawTarot(spreadSize) },
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("draw_tarot_button")
                ) { Text("Xào & Rút bài") }
                if (spread.isNotEmpty() && revealed.size < spread.size) {
                    OutlinedButton(
                        onClick = viewModel::revealAllTarot,
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Lật tất cả", color = ChampagneGold) }
                }
            }
        }

        if (spread.isNotEmpty()) {
            val chunks = spread.chunked(3)
            chunks.forEachIndexed { chunkIdx, row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEachIndexed { localIdx, drawn ->
                        val globalIdx = chunkIdx * 3 + localIdx
                        TarotFlipCard(
                            drawn = drawn,
                            revealed = globalIdx in revealed,
                            onToggleReveal = { viewModel.revealTarotIndex(globalIdx) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }

            if (revealed.isNotEmpty()) {
                spread.forEachIndexed { idx, drawn ->
                    if (idx in revealed) {
                        MysticCard(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${drawn.positionLabel}: ${drawn.card.nameVi}", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                GoldTagChip(if (drawn.reversed) "Ngược" else "Xuôi", if (drawn.reversed) RoseCarnelian else JadeEmerald)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Từ khóa: ${if (drawn.reversed) drawn.card.reversedKeywords else drawn.card.uprightKeywords}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AntiqueGold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (drawn.reversed) drawn.card.reversedMeaning else drawn.card.uprightMeaning,
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryText
                            )
                            Spacer(Modifier.height(4.dp))
                            Text("Tiền kiếp / Tâm thức: ${drawn.card.pastLifeNote}", style = MaterialTheme.typography.bodySmall, color = NebulaViolet)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            val cardsDesc = spread.joinToString("; ") {
                                "${it.positionLabel}: ${it.card.nameVi} (${if (it.reversed) "Ngược" else "Xuôi"})"
                            }
                            viewModel.askOracleWithContext("Giải mã trải bài Tarot cho ${domain.labelVi}. Câu hỏi: '${question.ifBlank { "Tổng quan" }}'. Các lá bài: $cardsDesc.")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("Nhờ Thầy AI giải sâu") }
                    OutlinedButton(
                        onClick = {
                            val syms = spread.map { "${it.card.nameVi} (${if (it.reversed) "Ngược" else "Xuôi"})" }
                            viewModel.saveReadingToJournal(
                                ReadingCategory.TAROT,
                                "Tarot ${spread.size} lá · ${domain.shortVi}",
                                question,
                                syms.joinToString(" · "),
                                spread.joinToString("\n\n") { "${it.positionLabel}: ${it.card.nameVi}\n${if (it.reversed) it.card.reversedMeaning else it.card.uprightMeaning}" },
                                syms
                            )
                        },
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Lưu", color = ChampagneGold) }
                }
            }
        }
    }
}
