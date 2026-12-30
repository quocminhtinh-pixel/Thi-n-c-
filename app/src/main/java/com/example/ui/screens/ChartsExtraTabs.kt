package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BirthProfile
import com.example.data.GenderOption
import com.example.data.LifeDomain
import com.example.data.ReadingCategory
import com.example.esoteric.AstrologyNumerologyEngine
import com.example.esoteric.EasternSystemsEngine
import com.example.esoteric.WesternSystemsEngine
import com.example.ui.components.GoldTagChip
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
import com.example.ui.theme.SkyAir
import com.example.viewmodel.ThienCoViewModel

@Composable
fun AstrologyAndNodesSection(profile: BirthProfile, domain: LifeDomain, viewModel: ThienCoViewModel) {
    val astro = remember(profile) {
        AstrologyNumerologyEngine.calculateAstrology(
            profile.birthYear.toInt(), profile.birthMonth.toInt(), profile.birthDay.toInt(), profile.birthHourIndex.toInt()
        )
    }
    val nodes = remember(profile) {
        WesternSystemsEngine.calculateLunarNodes(
            profile.birthYear.toInt(), profile.birthMonth.toInt(), profile.birthDay.toInt()
        )
    }
    var partnerSignIdx by remember { mutableIntStateOf(6) }
    val synastry = remember(astro, partnerSignIdx) {
        WesternSystemsEngine.calculateSynastry(astro.sunSign, AstrologyNumerologyEngine.zodiacSigns[partnerSignIdx])
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MysticCard(highlight = true, modifier = Modifier.fillMaxWidth()) {
            Text("Bộ Ba Chiêm Tinh Bản Đồ Sao", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TriadBox("Mặt Trời", astro.sunSign.symbol, astro.sunSign.nameVi, AntiqueGold, Modifier.weight(1f))
                TriadBox("Mặt Trăng", astro.moonSign.symbol, astro.moonSign.nameVi, NebulaViolet, Modifier.weight(1f))
                TriadBox("Cung Mọc", astro.risingSign.symbol, astro.risingSign.nameVi, SkyAir, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Text("${astro.sunSign.nameVi} (${astro.sunSign.dateRange}): ${astro.sunSign.traits}", style = MaterialTheme.typography.bodyMedium, color = MistText)
        }

        MysticCard(modifier = Modifier.fillMaxWidth()) {
            Text("La Hầu – Kế Đuôi (Tiền Kiếp & Sứ Mệnh)", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoldTagChip("La Hầu: ${nodes.northNode.symbol} ${nodes.northNode.nameVi}", JadeEmerald)
                GoldTagChip("Kế Đuôi: ${nodes.southNode.symbol} ${nodes.southNode.nameVi}", NebulaViolet)
            }
            Spacer(Modifier.height(8.dp))
            Text(nodes.pastLifeGifts, style = MaterialTheme.typography.bodySmall, color = MistText)
            Spacer(Modifier.height(6.dp))
            Text(nodes.soulMission, style = MaterialTheme.typography.bodySmall, color = IvoryText)
        }

        MysticCard(modifier = Modifier.fillMaxWidth()) {
            Text("Hợp Duyên Hoàng Đạo (Synastry)", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { partnerSignIdx = (partnerSignIdx + 11) % 12 },
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f)),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("‹", color = ChampagneGold, fontSize = 20.sp) }
                Text(
                    text = "${synastry.signB.symbol} ${synastry.signB.nameVi}",
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = { partnerSignIdx = (partnerSignIdx + 1) % 12 },
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f)),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("›", color = ChampagneGold, fontSize = 20.sp) }
            }
            Spacer(Modifier.height(8.dp))
            Text("Điểm tương hợp: ${synastry.score}/100 · ${synastry.chemistry}", style = MaterialTheme.typography.titleSmall, color = JadeEmerald)
            Text("Tình duyên: ${synastry.loveAdvice}", style = MaterialTheme.typography.bodySmall, color = MistText)
            Text("Công việc: ${synastry.workAdvice}", style = MaterialTheme.typography.bodySmall, color = MistText)
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    viewModel.askOracleWithContext("Phân tích Chiêm Tinh (Mặt Trời ${astro.sunSign.nameVi}, Trăng ${astro.moonSign.nameVi}, Mọc ${astro.risingSign.nameVi}) và trục Tiền kiếp La Hầu ${nodes.northNode.nameVi} / Kế Đuôi ${nodes.southNode.nameVi} cho ${domain.labelVi}.")
                },
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("Luận AI Chiêm Tinh & Tiền Kiếp") }
        }
    }
}

@Composable
private fun TriadBox(label: String, symbol: String, name: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = DimText)
            Text(symbol, fontSize = 26.sp, color = accent)
            Text(name, style = MaterialTheme.typography.labelLarge, color = IvoryText, maxLines = 1)
        }
    }
}

@Composable
fun NumerologySection(profile: BirthProfile, domain: LifeDomain, viewModel: ThienCoViewModel) {
    val report = remember(profile) {
        AstrologyNumerologyEngine.calculateNumerology(
            profile.displayName, profile.birthYear.toInt(), profile.birthMonth.toInt(), profile.birthDay.toInt(), viewModel.todaySolar.third
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MysticCard(highlight = true, modifier = Modifier.fillMaxWidth()) {
            Text("Thần Số Học Pythagoras", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumMetric("Đường Đời", report.lifePath, AntiqueGold, Modifier.weight(1f))
                NumMetric("Sứ Mệnh", report.expression, NebulaViolet, Modifier.weight(1f))
                NumMetric("Linh Hồn", report.soulUrge, RoseCarnelian, Modifier.weight(1f))
                NumMetric("Năm CN", report.personalYear, JadeEmerald, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Text(report.lifePathMeaning, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
            Spacer(Modifier.height(8.dp))
            Text("Chỉ số Nợ Nghiệp Quá Khứ", style = MaterialTheme.typography.titleSmall, color = AntiqueGold)
            Text(report.karmicNote, style = MaterialTheme.typography.bodySmall, color = MistText)
        }

        MysticCard(modifier = Modifier.fillMaxWidth()) {
            Text("Biểu Đồ Ngày Sinh (3×3)", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
            Spacer(Modifier.height(8.dp))
            val gridRows = listOf(listOf(3, 6, 9), listOf(2, 5, 8), listOf(1, 4, 7))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                gridRows.forEach { r ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        r.forEach { digit ->
                            val cnt = report.matrixCounts[digit] ?: 0
                            Surface(
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = if (cnt > 0) AntiqueGold.copy(alpha = 0.16f) else ObsidianVoid,
                                border = BorderStroke(1.dp, if (cnt > 0) AntiqueGold.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (cnt > 0) digit.toString().repeat(cnt.coerceAtMost(4)) else "·",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (cnt > 0) ChampagneGold else DimText
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { viewModel.askOracleWithContext("Phân tích Thần Số Học (Đường đời ${report.lifePath}, Sứ mệnh ${report.expression}, Linh hồn ${report.soulUrge}, Nợ nghiệp ${report.karmicDebts}) cho ${domain.labelVi}.") },
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("Luận AI Thần Số & Nợ Nghiệp") }
        }
    }
}

@Composable
private fun NumMetric(label: String, value: Int, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$value", style = MaterialTheme.typography.headlineMedium, color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MistText, maxLines = 1)
        }
    }
}

@Composable
fun FengShuiAndCanXuongSection(profile: BirthProfile, domain: LifeDomain, viewModel: ThienCoViewModel) {
    val fs = remember(profile) { EasternSystemsEngine.calculateFengShui(profile.birthYear.toInt(), GenderOption.fromCode(profile.gender)) }
    val cx = remember(profile) { EasternSystemsEngine.calculateCanXuong(profile) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MysticCard(highlight = true, modifier = Modifier.fillMaxWidth()) {
            Text("Cân Xương Tính Số", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${cx.luong} Lượng ${cx.chi} Chỉ", style = MaterialTheme.typography.headlineSmall, color = AntiqueGold)
                GoldTagChip(cx.tier, JadeEmerald)
            }
            Spacer(Modifier.height(6.dp))
            Text("“${cx.verse}”", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = IvoryText)
            Spacer(Modifier.height(4.dp))
            Text(cx.interpretation, style = MaterialTheme.typography.bodySmall, color = MistText)
        }

        MysticCard(modifier = Modifier.fillMaxWidth()) {
            Text("Bát Trạch Phong Thủy", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoldTagChip(fs.cungPhi, AntiqueGold)
                GoldTagChip(fs.group, NebulaViolet)
            }
            Spacer(Modifier.height(6.dp))
            Text("Màu hợp: ${fs.luckyColors}", style = MaterialTheme.typography.bodySmall, color = MistText)
            Text("Số cát lành: ${fs.luckyNumbers}", style = MaterialTheme.typography.bodySmall, color = MistText)
            Spacer(Modifier.height(8.dp))
            fs.directions.forEach { d ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${d.direction} · ${d.star}", style = MaterialTheme.typography.labelLarge, color = if (d.isGood) JadeEmerald else RoseCarnelian)
                    Text(if (d.isGood) "Cát" else "Hung", style = MaterialTheme.typography.labelSmall, color = if (d.isGood) JadeEmerald else RoseCarnelian)
                }
                Text(d.meaning, style = MaterialTheme.typography.bodySmall, color = DimText)
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { viewModel.askOracleWithContext("Gợi ý phong thủy ứng dụng cho cung phi ${fs.cungPhi} (${fs.group}) và cân xương ${cx.luong} lượng ${cx.chi} chỉ cho ${domain.labelVi}.") },
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("Tư vấn Phong Thủy AI") }
        }
    }
}

@Composable
fun CompatibilitySection(profile: BirthProfile, viewModel: ThienCoViewModel) {
    var yearA by remember(profile) { mutableIntStateOf(profile.birthYear.toInt()) }
    var yearB by remember { mutableIntStateOf(1998) }
    val report = remember(yearA, yearB) { EasternSystemsEngine.calculateCompatibility(yearA, yearB) }

    MysticCard(highlight = true, modifier = Modifier.fillMaxWidth()) {
        Text("Xem Tuổi Hợp / Xung (Đông Phương)", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
        Spacer(Modifier.height(10.dp))
        YearStepperRow("Năm sinh A", yearA) { yearA = it }
        Spacer(Modifier.height(8.dp))
        YearStepperRow("Năm sinh B", yearB) { yearB = it }
        Spacer(Modifier.height(14.dp))
        Text("${report.score}/100 · ${report.level}", style = MaterialTheme.typography.headlineSmall, color = if (report.score >= 75) JadeEmerald else AntiqueGold)
        Spacer(Modifier.height(6.dp))
        Text("• ${report.personA}  &  ${report.personB}", style = MaterialTheme.typography.bodySmall, color = IvoryText)
        Text("• Địa chi: ${report.animalRelation}", style = MaterialTheme.typography.bodySmall, color = MistText)
        Text("• Ngũ hành: ${report.elementRelation}", style = MaterialTheme.typography.bodySmall, color = MistText)
        Spacer(Modifier.height(8.dp))
        Text("Tình duyên: ${report.loveNote}", style = MaterialTheme.typography.bodySmall, color = IvoryText)
        Text("Kinh doanh: ${report.businessNote}", style = MaterialTheme.typography.bodySmall, color = IvoryText)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { viewModel.askOracleWithContext("Phân tích chi tiết độ hợp tuổi giữa $yearA (${report.personA}) và $yearB (${report.personB}) trong tình duyên và hợp tác làm ăn.") },
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) { Text("Luận AI") }
            OutlinedButton(
                onClick = {
                    viewModel.saveReadingToJournal(
                        ReadingCategory.COMPATIBILITY,
                        "Hợp tuổi $yearA & $yearB",
                        "Tình duyên & Kinh doanh",
                        "${report.score}/100 · ${report.level}",
                        "${report.animalRelation}\n${report.elementRelation}\n${report.loveNote}\n${report.businessNote}",
                        listOf("$yearA", "$yearB", report.level)
                    )
                },
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("Lưu", color = ChampagneGold) }
        }
    }
}

@Composable
private fun YearStepperRow(label: String, year: Int, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MistText, modifier = Modifier.width(88.dp))
        OutlinedButton(onClick = { onChange((year - 1).coerceAtLeast(1920)) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("−", color = ChampagneGold) }
        Text("$year", style = MaterialTheme.typography.titleMedium, color = ChampagneGold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        OutlinedButton(onClick = { onChange((year + 1).coerceAtMost(2030)) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("+", color = ChampagneGold) }
    }
}

@Composable
fun HumanDesignSection(profile: BirthProfile, domain: LifeDomain, viewModel: ThienCoViewModel) {
    val hd = remember(profile) { WesternSystemsEngine.calculateHumanDesign(profile) }
    MysticCard(highlight = true, modifier = Modifier.fillMaxWidth()) {
        Text("Human Design (Bản Đồ Năng Lượng)", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
        Spacer(Modifier.height(10.dp))
        GoldTagChip(hd.typeName, SkyAir)
        Spacer(Modifier.height(8.dp))
        Text("Chiến lược: ${hd.strategy}", style = MaterialTheme.typography.titleSmall, color = IvoryText)
        Text("Thẩm quyền nội tại: ${hd.authority}", style = MaterialTheme.typography.titleSmall, color = AntiqueGold)
        Text("Chủ đề cốt lõi: ${hd.theme}", style = MaterialTheme.typography.bodySmall, color = JadeEmerald)
        Spacer(Modifier.height(8.dp))
        Text(hd.description, style = MaterialTheme.typography.bodyMedium, color = MistText)
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { viewModel.askOracleWithContext("Phân tích cách vận dụng nhóm Human Design ${hd.typeName} (chiến lược: ${hd.strategy}) vào ${domain.labelVi}.") },
            colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) { Text("Luận AI Human Design") }
    }
}
