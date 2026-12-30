package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.StreamUiState
import com.example.esoteric.AstrologyNumerologyEngine
import com.example.esoteric.LunarCalendarEngine
import com.example.ui.components.DomainSelectorRow
import com.example.ui.components.GoldTagChip
import com.example.ui.components.LocalArtworkImage
import com.example.ui.components.MysticCard
import com.example.ui.components.SectionHeading
import com.example.ui.theme.AmberFire
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DimText
import com.example.ui.theme.IndigoCard
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JadeEmerald
import com.example.ui.theme.MistText
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseCarnelian
import com.example.ui.theme.SkyAir
import com.example.viewmodel.AppTab
import com.example.viewmodel.ThienCoViewModel

private data class MethodTileData(
    val title: String,
    val subtitle: String,
    val badge: String,
    val accent: Color,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(viewModel: ThienCoViewModel) {
    val profilesState by viewModel.profilesState.collectAsStateWithLifecycle()
    val selectedDomain by viewModel.selectedDomain.collectAsStateWithLifecycle()
    val profile = remember(profilesState) { viewModel.activeProfile() }
    val today = viewModel.todayLunar
    val dailyCard = viewModel.dailyTarotCard

    val profileLunar = remember(profile) {
        LunarCalendarEngine.calculateLunarInfo(
            profile.birthDay.toInt(), profile.birthMonth.toInt(), profile.birthYear.toInt(), profile.birthHourIndex.toInt()
        )
    }
    val profileAstro = remember(profile) {
        AstrologyNumerologyEngine.calculateAstrology(
            profile.birthYear.toInt(), profile.birthMonth.toInt(), profile.birthDay.toInt(), profile.birthHourIndex.toInt()
        )
    }
    val profileNum = remember(profile) {
        AstrologyNumerologyEngine.calculateNumerology(
            profile.displayName, profile.birthYear.toInt(), profile.birthMonth.toInt(), profile.birthDay.toInt(), viewModel.todaySolar.third
        )
    }

    val easternMethods = remember(viewModel) {
        listOf(
            MethodTileData("Tử Vi Đẩu Số", "12 cung · 14 chính tinh · Đại vận", "Đông", AntiqueGold, Icons.Default.ViewModule) { viewModel.openChartSection(0) },
            MethodTileData("Bát Tự Tứ Trụ", "Tử Bình · Ngũ hành · Dụng thần", "Đông", AmberFire, Icons.Default.Balance) { viewModel.openChartSection(1) },
            MethodTileData("Kinh Dịch 64 Quẻ", "Gieo 3 xu · Hào động · Quẻ biến", "Đông", JadeEmerald, Icons.AutoMirrored.Filled.MenuBook) { viewModel.openDivinationSection(3) },
            MethodTileData("Xin Xăm Quan Âm", "Lắc ống xăm · Thơ giải 4 mặt", "Đông", RoseCarnelian, Icons.Default.Casino) { viewModel.openDivinationSection(4) },
            MethodTileData("Bát Trạch · Cân Xương", "Hướng cát hung · Lượng chỉ", "Đông", AntiqueGold, Icons.Default.Explore) { viewModel.openChartSection(4) },
            MethodTileData("Xem Hợp Tuổi", "Tam hợp · Tứ hành xung · Nạp âm", "Tình/Việc", RoseCarnelian, Icons.Default.Favorite) { viewModel.openChartSection(5) },
            MethodTileData("Sổ Mơ Huyền Học", "Giải mã điềm báo giấc chiêm bao", "Tâm linh", NebulaViolet, Icons.Default.Bedtime) { viewModel.openDivinationSection(6) }
        )
    }

    val westernMethods = remember(viewModel) {
        listOf(
            MethodTileData("Tarot 78 Lá", "RWS · 3 lá Quá khứ – Tương lai", "Tây", NebulaViolet, Icons.Default.Style) { viewModel.openDivinationSection(0) },
            MethodTileData("Bài Lenormand", "36 lá giải mã thực tiễn nhanh", "Tây", JadeEmerald, Icons.Default.AutoAwesome) { viewModel.openDivinationSection(1) },
            MethodTileData("Bài Tây 52 Lá", "Cơ · Rô · Tép · Bích quen thuộc", "Tây", RoseCarnelian, Icons.Default.Style) { viewModel.openDivinationSection(2) },
            MethodTileData("Chiêm Tinh & Tiền Kiếp", "Hoàng Đạo · La Hầu – Kế Đuôi", "Tây", SkyAir, Icons.Default.NightsStay) { viewModel.openChartSection(2) },
            MethodTileData("Thần Số & Nghiệp", "Pythagoras · Nợ nghiệp 13/14/16/19", "Tây", AntiqueGold, Icons.Default.Psychology) { viewModel.openChartSection(3) },
            MethodTileData("Cổ Ngữ Runes", "24 đá Elder Futhark · 3 Norn", "Bắc Âu", AmberFire, Icons.Default.CompassCalibration) { viewModel.openDivinationSection(5) },
            MethodTileData("Human Design", "5 nhóm năng lượng · Chiến lược", "Hiện đại", SkyAir, Icons.Default.Hub) { viewModel.openChartSection(6) }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sweeping Hero Cosmos Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                LocalArtworkImage(
                    resId = R.drawable.img_hero_cosmos,
                    contentDescription = "Thiên bàn hôm nay",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianVoid.copy(alpha = 0.25f), ObsidianNight.copy(alpha = 0.72f), ObsidianNight)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GoldTagChip("${today.moonPhaseName} · ${today.moonIlluminationPct}%", ChampagneGold)
                        GoldTagChip(today.solarTerm, JadeEmerald)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Thiên Cơ",
                        style = MaterialTheme.typography.displaySmall,
                        color = ChampagneGold
                    )
                    Text(
                        text = "Hôm nay ${viewModel.todaySolar.first}/${viewModel.todaySolar.second}/${viewModel.todaySolar.third} · Âm lịch ${today.lunarDisplay} (${today.dayCanChi})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistText
                    )
                }
            }
        }

        // Life Domain Filter Strip
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "LĨNH VỰC BẠN ĐANG QUAN TÂM",
                    style = MaterialTheme.typography.labelMedium,
                    color = DimText
                )
                Spacer(Modifier.height(8.dp))
                DomainSelectorRow(selected = selectedDomain, onSelect = viewModel::selectDomain)
            }
        }

        // Active Profile Snapshot Card
        item {
            MysticCard(
                highlight = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("home_profile_card"),
                onClick = { viewModel.selectTab(AppTab.JOURNAL) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (profilesState is StreamUiState.Success && (profilesState as StreamUiState.Success).data.isNotEmpty())
                                "Hồ sơ: ${profile.displayName}" else "Chạm để thiết lập ngày sinh thật",
                            style = MaterialTheme.typography.titleLarge,
                            color = ChampagneGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${profileLunar.yearCanChi} · ${profileLunar.napAm} · ${profileAstro.sunSign.symbol} ${profileAstro.sunSign.nameVi}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistText
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = AntiqueGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f)),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = "Hồ sơ ngày sinh", tint = ChampagneGold, modifier = Modifier.size(22.dp))
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoldTagChip("Đường đời ${profileNum.lifePath}", AntiqueGold)
                    GoldTagChip("Trăng ${profileAstro.moonSign.nameVi}", NebulaViolet)
                    GoldTagChip("Năm ${profileNum.personalYear}", JadeEmerald)
                }
            }
        }

        // Daily Tarot + Quick Ask AI Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MysticCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("daily_tarot_card"),
                    onClick = { viewModel.openDivinationSection(0) }
                ) {
                    Text("Lá bài hôm nay", style = MaterialTheme.typography.labelMedium, color = AntiqueGold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${dailyCard.suit.symbol} ${dailyCard.nameVi}",
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = dailyCard.uprightKeywords,
                        style = MaterialTheme.typography.bodySmall,
                        color = MistText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                MysticCard(
                    highlight = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_ai_card"),
                    onClick = {
                        viewModel.askOracleWithContext(
                            "Hãy tổng quan vận trình hôm nay (${today.lunarDisplay} - ${today.dayCanChi}) và lời khuyên cho lĩnh vực ${selectedDomain.labelVi}."
                        )
                    }
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.height(6.dp))
                    Text("Hỏi Thầy AI", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Luận tổng hợp Đông – Tây cho ${selectedDomain.shortVi.lowercase()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Eastern Suite Section
        item {
            SectionHeading(
                title = "Huyền Học Phương Đông",
                subtitle = "7 bộ môn cổ điển từ Tử Vi, Bát Tự đến Xin Xăm & Phong Thủy",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        items(easternMethods.size) { index ->
            MethodListRow(
                data = easternMethods[index],
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Western Suite Section
        item {
            Spacer(Modifier.height(4.dp))
            SectionHeading(
                title = "Huyền Học Phương Tây & Hiện Đại",
                subtitle = "7 hệ thống từ Tarot, Lenormand, Bài Tây đến La Hầu & Human Design",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        items(westernMethods.size) { index ->
            MethodListRow(
                data = westernMethods[index],
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun MethodListRow(
    data: MethodTileData,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = data.onClick),
        shape = RoundedCornerShape(16.dp),
        color = IndigoCard.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, data.accent.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = data.accent.copy(alpha = 0.14f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(data.icon, contentDescription = data.title, tint = data.accent, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = data.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = IvoryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = data.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MistText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            GoldTagChip(data.badge, data.accent)
        }
    }
}
