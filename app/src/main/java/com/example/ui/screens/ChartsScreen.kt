package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BirthProfile
import com.example.data.LifeDomain
import com.example.data.ReadingCategory
import com.example.esoteric.EasternSystemsEngine
import com.example.esoteric.LunarCalendarEngine
import com.example.esoteric.TuViEngine
import com.example.esoteric.TuViPalace
import com.example.ui.components.DomainSelectorRow
import com.example.ui.components.GoldTagChip
import com.example.ui.components.MysticCard
import com.example.ui.components.SectionHeading
import com.example.ui.theme.AmberFire
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DimText
import com.example.ui.theme.IndigoCard
import com.example.ui.theme.IndigoCardElevated
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JadeEmerald
import com.example.ui.theme.MistText
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseCarnelian
import com.example.ui.theme.SkyAir
import com.example.viewmodel.ThienCoViewModel

private val CHART_TABS = listOf(
    "Tử Vi 12 Cung",
    "Bát Tự",
    "Chiêm Tinh",
    "Thần Số",
    "Bát Trạch & Xương",
    "Hợp Tuổi",
    "Human Design"
)

@Composable
fun ChartsScreen(viewModel: ThienCoViewModel) {
    val profilesState by viewModel.profilesState.collectAsStateWithLifecycle()
    val subTab by viewModel.chartsSubTab.collectAsStateWithLifecycle()
    val domain by viewModel.selectedDomain.collectAsStateWithLifecycle()
    val profile = remember(profilesState) { viewModel.activeProfile() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeading(
                title = "Lá Số & Xem Mệnh",
                subtitle = "Hồ sơ đang xem: ${profile.displayName} (${profile.birthDay}/${profile.birthMonth}/${profile.birthYear})"
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CHART_TABS.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = subTab == idx,
                        onClick = { viewModel.setChartsSubTab(idx) },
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
        }

        item {
            when (subTab) {
                0 -> TuViSection(profile, domain, viewModel)
                1 -> BatTuSection(profile, domain, viewModel)
                2 -> AstrologyAndNodesSection(profile, domain, viewModel)
                3 -> NumerologySection(profile, domain, viewModel)
                4 -> FengShuiAndCanXuongSection(profile, domain, viewModel)
                5 -> CompatibilitySection(profile, viewModel)
                else -> HumanDesignSection(profile, domain, viewModel)
            }
        }
    }
}

@Composable
private fun TuViSection(profile: BirthProfile, domain: LifeDomain, viewModel: ThienCoViewModel) {
    val chart = remember(profile) { TuViEngine.calculateChart(profile) }
    var selectedBranch by remember(chart) { mutableIntStateOf(chart.menhBranchIndex) }
    val selectedPalace = chart.palaces[selectedBranch]

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Traditional 4x4 grid with central Thien Ban
        val layoutRows = listOf(
            listOf(5, 6, 7, 8),
            listOf(4, -1, -1, 9),
            listOf(3, -1, -1, 10),
            listOf(2, 1, 0, 11)
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ObsidianVoid,
            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                layoutRows.forEachIndexed { rIdx, row ->
                    if (rIdx == 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TuViPalaceCell(chart.palaces[4], selectedBranch == 4, Modifier.weight(1f)) { selectedBranch = 4 }
                            // Center Thien Ban spanning 2 columns
                            Surface(
                                modifier = Modifier
                                    .weight(2f)
                                    .height(148.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = IndigoCardElevated.copy(alpha = 0.9f),
                                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("THIÊN BÀN", style = MaterialTheme.typography.labelMedium, color = AntiqueGold)
                                    Spacer(Modifier.height(4.dp))
                                    Text(chart.profileName, style = MaterialTheme.typography.titleMedium, color = ChampagneGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(chart.lunarInfo.yearCanChi, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                                    Text(chart.cucName, style = MaterialTheme.typography.bodySmall, color = JadeEmerald)
                                    Text(chart.lunarInfo.napAm, style = MaterialTheme.typography.labelSmall, color = MistText, maxLines = 1)
                                    Spacer(Modifier.height(4.dp))
                                    Text("Mệnh chủ: ${chart.menhChu}", style = MaterialTheme.typography.labelSmall, color = DimText, maxLines = 1)
                                    Text("Thân chủ: ${chart.thanChu}", style = MaterialTheme.typography.labelSmall, color = DimText, maxLines = 1)
                                }
                            }
                            TuViPalaceCell(chart.palaces[9], selectedBranch == 9, Modifier.weight(1f)) { selectedBranch = 9 }
                        }
                    } else if (rIdx == 2) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TuViPalaceCell(chart.palaces[3], selectedBranch == 3, Modifier.weight(1f)) { selectedBranch = 3 }
                            Box(
                                modifier = Modifier
                                    .weight(2f)
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${chart.amDuongLabel} · Âm: ${chart.lunarInfo.lunarDisplay}\nChạm vào từng cung để xem sao",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DimText
                                )
                            }
                            TuViPalaceCell(chart.palaces[10], selectedBranch == 10, Modifier.weight(1f)) { selectedBranch = 10 }
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            row.forEach { branchIdx ->
                                TuViPalaceCell(
                                    palace = chart.palaces[branchIdx],
                                    selected = selectedBranch == branchIdx,
                                    modifier = Modifier.weight(1f),
                                    onClick = { selectedBranch = branchIdx }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Detail Card for Selected Palace
        MysticCard(highlight = true, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cung ${selectedPalace.palaceName} (${selectedPalace.branchName})${if (selectedPalace.isBodyPalace) " · Thân" else ""}",
                    style = MaterialTheme.typography.titleLarge,
                    color = ChampagneGold
                )
                GoldTagChip("ĐV ${selectedPalace.daiVanStartAge}", JadeEmerald)
            }
            Spacer(Modifier.height(4.dp))
            Text(selectedPalace.meaning, style = MaterialTheme.typography.bodySmall, color = MistText)
            if (selectedPalace.hasTuan || selectedPalace.hasTriet) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (selectedPalace.hasTuan) GoldTagChip("Tuần Trung", RoseCarnelian)
                    if (selectedPalace.hasTriet) GoldTagChip("Triệt Lộ", RoseCarnelian)
                }
            }
            Spacer(Modifier.height(10.dp))
            selectedPalace.stars.forEach { star ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (star.isMain) "★ ${star.name}" else "· ${star.name}",
                        style = if (star.isMain) MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodySmall,
                        color = when {
                            star.isMain -> ChampagneGold
                            star.isAuspicious -> JadeEmerald
                            else -> RoseCarnelian
                        }
                    )
                    Text(star.note, style = MaterialTheme.typography.labelSmall, color = DimText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        viewModel.askOracleWithContext(
                            "Hãy luận giải chuyên sâu cung ${selectedPalace.palaceName} (${selectedPalace.branchName}) với các sao ${selectedPalace.stars.joinToString { it.name }} và ảnh hưởng đến ${domain.labelVi}."
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("tuvi_ask_ai_button")
                ) { Text("Luận AI cung này") }
                OutlinedButton(
                    onClick = {
                        viewModel.saveReadingToJournal(
                            category = ReadingCategory.TUVI,
                            title = "Lá số Tử Vi · ${chart.profileName}",
                            question = domain.labelVi,
                            summary = "${chart.cucName}, Mệnh tại ${LunarCalendarEngine.CHI[chart.menhBranchIndex]}, cung ${selectedPalace.palaceName}.",
                            details = selectedPalace.stars.joinToString("\n") { "${it.name}: ${it.note}" },
                            symbols = selectedPalace.stars.take(6).map { it.name }
                        )
                    },
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("tuvi_save_button")
                ) { Text("Lưu", color = ChampagneGold) }
            }
        }
    }
}

@Composable
private fun TuViPalaceCell(
    palace: TuViPalace,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val mainStars = palace.stars.filter { it.isMain }
    Surface(
        modifier = modifier
            .height(92.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) AntiqueGold.copy(alpha = 0.18f) else IndigoCard.copy(alpha = 0.92f),
        border = BorderStroke(if (selected) 1.4.dp else 0.7.dp, if (selected) AntiqueGold else Color.White.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(5.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = palace.palaceName.take(6),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (palace.palaceName == "Mệnh" || palace.isBodyPalace) ChampagneGold else MistText,
                    maxLines = 1
                )
                Text("${palace.daiVanStartAge}", fontSize = 8.sp, color = DimText)
            }
            Column {
                if (mainStars.isEmpty()) {
                    Text("Vô Chính Diệu", fontSize = 8.sp, color = DimText, maxLines = 1)
                } else {
                    mainStars.take(2).forEach { s ->
                        Text(s.name, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = ChampagneGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(palace.branchName, fontSize = 8.sp, color = NebulaViolet)
                if (palace.hasTuan || palace.hasTriet) {
                    Text(if (palace.hasTriet) "Triệt" else "Tuần", fontSize = 7.sp, color = RoseCarnelian)
                }
            }
        }
    }
}

@Composable
private fun BatTuSection(profile: BirthProfile, domain: LifeDomain, viewModel: ThienCoViewModel) {
    val report = remember(profile) { EasternSystemsEngine.calculateBatTu(profile) }
    val elColors = mapOf(
        "Kim" to ChampagneGold, "Mộc" to JadeEmerald, "Thủy" to SkyAir, "Hỏa" to AmberFire, "Thổ" to AntiqueGold
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MysticCard(highlight = true, modifier = Modifier.fillMaxWidth()) {
            Text("Tứ Trụ Bát Tự (Tử Bình)", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                report.pillars.forEach { p ->
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianVoid.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(p.title, style = MaterialTheme.typography.labelSmall, color = DimText)
                            Spacer(Modifier.height(4.dp))
                            Text(p.can, style = MaterialTheme.typography.titleMedium, color = elColors[p.canElement] ?: ChampagneGold)
                            Text(p.chi, style = MaterialTheme.typography.titleMedium, color = elColors[p.chiElement] ?: IvoryText)
                            Spacer(Modifier.height(2.dp))
                            Text("${p.canElement}/${p.chiElement}", style = MaterialTheme.typography.labelSmall, color = MistText)
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("Phân bổ Ngũ Hành", style = MaterialTheme.typography.titleSmall, color = AntiqueGold)
            Spacer(Modifier.height(6.dp))
            report.elementCounts.forEach { (el, cnt) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(el, style = MaterialTheme.typography.labelLarge, color = elColors[el] ?: IvoryText, modifier = Modifier.width(46.dp))
                    LinearProgressIndicator(
                        progress = { (cnt / 8f).coerceIn(0.05f, 1f) },
                        color = elColors[el] ?: AntiqueGold,
                        trackColor = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.weight(1f).height(8.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("$cnt", style = MaterialTheme.typography.labelLarge, color = IvoryText)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(report.summary, style = MaterialTheme.typography.bodyMedium, color = MistText)
            Spacer(Modifier.height(6.dp))
            GoldTagChip("Dụng thần: ${report.weakestElement}", JadeEmerald)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { viewModel.askOracleWithContext("Hãy luận giải Bát Tự Tứ Trụ (${report.pillars.joinToString { "${it.title}: ${it.can} ${it.chi}" }}) cho lĩnh vực ${domain.labelVi}.") },
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianVoid),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Luận AI Bát Tự") }
                OutlinedButton(
                    onClick = {
                        viewModel.saveReadingToJournal(
                            ReadingCategory.BATTU,
                            "Bát Tự Tứ Trụ · ${profile.displayName}",
                            domain.labelVi,
                            "Nhật chủ ${report.dayMaster} (${report.dayMasterElement}), Dụng thần ${report.weakestElement}.",
                            report.summary,
                            report.pillars.map { "${it.title}: ${it.can} ${it.chi}" }
                        )
                    },
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Lưu", color = ChampagneGold) }
            }
        }
    }
}
