package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.LifeDomain
import com.example.data.ReadingCategory
import com.example.esoteric.EasternSystemsEngine
import com.example.ui.components.GoldTagChip
import com.example.ui.components.HexagramCanvasView
import com.example.ui.components.LocalArtworkImage
import com.example.ui.components.MysticCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DimText
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JadeEmerald
import com.example.ui.theme.MistText
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseCarnelian
import com.example.viewmodel.ThienCoViewModel

@Composable
fun LenormandTabSection(question: String, domain: LifeDomain, viewModel: ThienCoViewModel) {
    val cards by viewModel.lenormandSpread.collectAsStateWithLifecycle()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MysticCard(modifier = Modifier.fillMaxWidth()) {
            Text("Bài Lenormand (36 Lá Thực Tiễn)", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
            Text("Giải đáp thẳng thắn, cụ thể về tình cảm, tin tức, tiền bạc và công việc.", style = MaterialTheme.typography.bodySmall, color = MistText)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { viewModel.drawLenormand(3) },
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Rút 3 lá") }
                OutlinedButton(
                    onClick = { viewModel.drawLenormand(5) },
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Rút 5 lá", color = ChampagneGold) }
            }
        }
        cards.forEach { card ->
            MysticCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(card.symbol, fontSize = 26.sp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("#${card.number} ${card.nameVi} (${card.nameEn})", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                            Text(card.domainTip, style = MaterialTheme.typography.bodySmall, color = DimText)
                        }
                    }
                    GoldTagChip(
                        card.polarity,
                        when (card.polarity) { "Tích cực" -> JadeEmerald; "Thận trọng" -> RoseCarnelian; else -> NebulaViolet }
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(card.meaning, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
            }
        }
        if (cards.isNotEmpty()) {
            Button(
                onClick = { viewModel.askOracleWithContext("Ghép ý nghĩa chuỗi Lenormand: ${cards.joinToString(" → ") { it.nameVi }} cho ${domain.labelVi}. Câu hỏi: $question") },
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("Ghép & Luận AI Lenormand") }
        }
    }
}

@Composable
fun PlayingCardsTabSection(question: String, domain: LifeDomain, viewModel: ThienCoViewModel) {
    val cards by viewModel.playingCardsSpread.collectAsStateWithLifecycle()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MysticCard(modifier = Modifier.fillMaxWidth()) {
            Text("Bói Bài Tây (52 Lá Phổ Biến)", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
            Text("♥ Cơ (Tình duyên) · ♦ Rô (Tài lộc) · ♣ Tép (Công danh) · ♠ Bích (Thử thách)", style = MaterialTheme.typography.bodySmall, color = MistText)
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { viewModel.drawPlayingCards(3) },
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("Rút 3 lá Bài Tây") }
        }
        if (cards.isNotEmpty()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                cards.forEach { c ->
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianVoid,
                        border = BorderStroke(1.dp, if (c.isRed) RoseCarnelian.copy(alpha = 0.7f) else AntiqueGold.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${c.rank}${c.suitSymbol}", style = MaterialTheme.typography.headlineSmall, color = if (c.isRed) RoseCarnelian else ChampagneGold)
                            Text(c.suitNameVi, style = MaterialTheme.typography.labelSmall, color = DimText)
                            Spacer(Modifier.height(6.dp))
                            Text(c.meaning, style = MaterialTheme.typography.bodySmall, color = IvoryText, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
            Button(
                onClick = { viewModel.askOracleWithContext("Luận giải 3 lá Bài Tây: ${cards.joinToString { "${it.rank} ${it.suitNameVi}" }} cho ${domain.labelVi}. Câu hỏi: $question") },
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("Luận AI Bài Tây") }
        }
    }
}

@Composable
fun IChingTabSection(question: String, domain: LifeDomain, viewModel: ThienCoViewModel) {
    val cast by viewModel.ichingCast.collectAsStateWithLifecycle()
    val building by viewModel.ichingBuildingLines.collectAsStateWithLifecycle()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
                LocalArtworkImage(R.drawable.img_iching_altar, "Đàn gieo quẻ Kinh Dịch", Modifier.fillMaxSize())
                Box(
                    Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.88f))))
                )
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    Text("Kinh Dịch · 64 Quẻ Văn Vương", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
                    Text("Đã gieo: ${building.size}/6 hào (từ sơ hào đến thượng hào)", style = MaterialTheme.typography.bodySmall, color = MistText)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = viewModel::tossOneIChingLine,
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("iching_toss_one_button")
            ) { Text(if (building.size >= 6) "Gieo lại hào 1" else "Gieo 3 xu (hào ${building.size + 1})") }
            OutlinedButton(
                onClick = viewModel::castInstantIChing,
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("iching_instant_button")
            ) { Text("Lập quẻ nhanh", color = ChampagneGold) }
        }

        val currentCast = cast
        if (currentCast != null) {
            MysticCard(highlight = true, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        GoldTagChip(currentCast.primaryHexagram.trend, JadeEmerald)
                        Spacer(Modifier.height(6.dp))
                        Text("Quẻ #${currentCast.primaryHexagram.number}: ${currentCast.primaryHexagram.nameVi} (${currentCast.primaryHexagram.hanzi})", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
                        Text("${currentCast.primaryHexagram.upper.symbol} ${currentCast.primaryHexagram.upper.nameVi} / ${currentCast.primaryHexagram.lower.symbol} ${currentCast.primaryHexagram.lower.nameVi}", style = MaterialTheme.typography.bodySmall, color = NebulaViolet)
                    }
                    HexagramCanvasView(currentCast.primaryHexagram.bits, currentCast.movingLineIndices, Modifier.size(width = 72.dp, height = 84.dp))
                }
                Spacer(Modifier.height(10.dp))
                Text("Thoán từ: ${currentCast.primaryHexagram.judgment}", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                Spacer(Modifier.height(4.dp))
                Text("Lời khuyên: ${currentCast.primaryHexagram.advice}", style = MaterialTheme.typography.bodySmall, color = MistText)
                if (currentCast.movingLineIndices.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Hào động: ${currentCast.movingLineIndices.joinToString(", ")} → Biến thành quẻ #${currentCast.relatingHexagram.number} ${currentCast.relatingHexagram.nameVi}",
                        style = MaterialTheme.typography.titleSmall,
                        color = RoseCarnelian
                    )
                    Text(currentCast.relatingHexagram.advice, style = MaterialTheme.typography.bodySmall, color = DimText)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { viewModel.askOracleWithContext("Luận giải quẻ Kinh Dịch ${currentCast.primaryHexagram.nameVi} (hào động ${currentCast.movingLineIndices}), biến thành ${currentCast.relatingHexagram.nameVi} cho ${domain.labelVi}. Câu hỏi: $question") },
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("Luận AI quẻ Dịch") }
                    OutlinedButton(
                        onClick = {
                            viewModel.saveReadingToJournal(
                                ReadingCategory.ICHING,
                                "Kinh Dịch: ${currentCast.primaryHexagram.nameVi}",
                                question,
                                currentCast.primaryHexagram.judgment,
                                "${currentCast.primaryHexagram.advice}\nQuẻ biến: ${currentCast.relatingHexagram.nameVi}",
                                listOf(currentCast.primaryHexagram.nameVi, currentCast.relatingHexagram.nameVi)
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

@Composable
fun XamTabSection(question: String, domain: LifeDomain, viewModel: ThienCoViewModel) {
    val stick by viewModel.drawnXam.collectAsStateWithLifecycle()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MysticCard(modifier = Modifier.fillMaxWidth()) {
            Text("Xin Xăm Quan Âm (Lắc Ống Xăm)", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
            Text("Tĩnh tâm hướng về điều bạn mong hỏi rồi chạm lắc ống xăm.", style = MaterialTheme.typography.bodySmall, color = MistText)
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = viewModel::shakeXam,
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("shake_xam_button")
            ) { Text("Lắc Ống Xăm") }
        }
        val current = stick
        if (current != null) {
            MysticCard(highlight = true, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Quẻ Xăm số ${current.number} · ${current.title}", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
                    GoldTagChip(current.grade, if (current.grade.contains("Hạ")) RoseCarnelian else JadeEmerald)
                }
                Spacer(Modifier.height(8.dp))
                Text("“${current.poem}”", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium), color = IvoryText)
                Spacer(Modifier.height(10.dp))
                Text("• Tình duyên: ${current.love}", style = MaterialTheme.typography.bodySmall, color = MistText)
                Text("• Công danh: ${current.career}", style = MaterialTheme.typography.bodySmall, color = MistText)
                Text("• Tài lộc: ${current.wealth}", style = MaterialTheme.typography.bodySmall, color = MistText)
                Text("• Sức khỏe: ${current.health}", style = MaterialTheme.typography.bodySmall, color = MistText)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.askOracleWithContext("Giải sâu Quẻ Xăm số ${current.number} (${current.grade} - ${current.title}: ${current.poem}) cho ${domain.labelVi}. Câu hỏi: $question") },
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text("Nhờ Thầy AI giải xăm") }
            }
        }
    }
}

@Composable
fun RunesTabSection(question: String, domain: LifeDomain, viewModel: ThienCoViewModel) {
    val runes by viewModel.drawnRunes.collectAsStateWithLifecycle()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MysticCard(modifier = Modifier.fillMaxWidth()) {
            Text("Cổ Ngữ Bắc Âu (24 Đá Elder Futhark)", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
            Text("Rút 1 viên định hướng nhanh hoặc 3 viên Norn (Quá khứ – Hiện tại – Tương lai).", style = MaterialTheme.typography.bodySmall, color = MistText)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { viewModel.drawRunes(1) },
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Rút 1 đá") }
                OutlinedButton(
                    onClick = { viewModel.drawRunes(3) },
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Rút 3 đá Norn", color = ChampagneGold) }
            }
        }
        runes.forEach { d ->
            MysticCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(10.dp), color = ObsidianVoid, border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f)), modifier = Modifier.size(48.dp)) {
                            Box(contentAlignment = Alignment.Center) { Text(d.rune.symbol, fontSize = 26.sp, color = ChampagneGold) }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("${d.positionLabel}: ${d.rune.name}", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                            Text("Nhóm ${d.rune.aett} · ${d.rune.keywords}", style = MaterialTheme.typography.labelSmall, color = DimText)
                        }
                    }
                    GoldTagChip(if (d.reversed) "Ngược" else "Xuôi", if (d.reversed) RoseCarnelian else JadeEmerald)
                }
                Spacer(Modifier.height(6.dp))
                Text(if (d.reversed) d.rune.reversedMeaning else d.rune.uprightMeaning, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
            }
        }
        if (runes.isNotEmpty()) {
            Button(
                onClick = { viewModel.askOracleWithContext("Giải mã Cổ Ngữ Runes: ${runes.joinToString { "${it.positionLabel}: ${it.rune.name} (${if (it.reversed) "Ngược" else "Xuôi"})" }} cho ${domain.labelVi}. Câu hỏi: $question") },
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("Luận AI Cổ Ngữ Runes") }
        }
    }
}

@Composable
fun DreamTabSection(domain: LifeDomain, viewModel: ThienCoViewModel) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        EasternSystemsEngine.dreamDictionary.filter {
            query.isBlank() || it.keyword.contains(query, ignoreCase = true) || it.meaning.contains(query, ignoreCase = true)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Tìm hình ảnh trong giấc mơ (VD: Rắn, Nước, Rồng)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                viewModel.askOracleWithContext("Giải mã chi tiết giấc mơ của tôi liên quan tới: '${query.ifBlank { "giấc mơ kỳ lạ đêm qua" }}' dưới góc nhìn tâm linh và ${domain.labelVi}.")
            },
            colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) { Text("Nhờ Thầy AI giải giấc mơ bất kỳ") }
        filtered.forEach { d ->
            MysticCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(d.keyword, style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                    GoldTagChip(d.omen, if (d.omen.contains("Cát")) JadeEmerald else NebulaViolet)
                }
                Spacer(Modifier.height(4.dp))
                Text(d.meaning, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                Text("Con số gợi ý dân gian: ${d.luckyNumbers}", style = MaterialTheme.typography.labelSmall, color = DimText)
            }
        }
    }
}
