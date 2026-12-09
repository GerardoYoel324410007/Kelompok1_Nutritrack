@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.example.kelompok1_nutritrack

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Cookie
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// =====================================================================
// GAYA PER KELOMPOK PANGAN & WAKTU MAKAN
// =====================================================================

data class FoodGroupStyle(
    val shortLabel: String,   // label singkat untuk indikator "Isi Piringku"
    val emoji: String,
    val softColor: Color,     // latar lembut
    val textColor: Color,     // teks di atas latar lembut
    val accentColor: Color,   // garis tepi saat dipilih
    val gramGuide: String,    // patokan berat ukuran rumah tangga (DBMP Kemenkes)
)

fun FoodGroup.style(): FoodGroupStyle = when (this) {
    FoodGroup.KARBOHIDRAT -> FoodGroupStyle(
        "Karbo", "🍚", Color(0xFFFFF4E0), Color(0xFF8A5A00), Color(0xFFF2A93B),
        "Patokan: 1 centong nasi ≈ 100 g · 1 iris roti ≈ 20 g",
    )
    FoodGroup.PROTEIN_HEWANI -> FoodGroupStyle(
        "Hewani", "🍗", Color(0xFFFDEDE8), Color(0xFF8C2F1B), Color(0xFFE0674B),
        "Patokan: 1 potong sedang ayam/ikan ≈ 40 g · 1 butir telur ≈ 55 g",
    )
    FoodGroup.PROTEIN_NABATI -> FoodGroupStyle(
        "Nabati", "🥜", Color(0xFFF4EEE3), Color(0xFF6B4E1F), Color(0xFFB08A4E),
        "Patokan: 1 potong sedang tempe ≈ 25 g · 1 potong tahu ≈ 50 g",
    )
    FoodGroup.SAYURAN -> FoodGroupStyle(
        "Sayur", "🥦", Color(0xFFE4F5EB), Color(0xFF17603A), Color(0xFF2E9B5C),
        "Patokan: 1 mangkuk kecil sayur matang ≈ 100 g",
    )
    FoodGroup.BUAH -> FoodGroupStyle(
        "Buah", "🍎", Color(0xFFFCE9F0), Color(0xFF8A1F45), Color(0xFFD94C7A),
        "Patokan: 1 pisang ambon sedang ≈ 50 g · 1 potong pepaya ≈ 100 g",
    )
}

fun MealTime.icon(): ImageVector = when (this) {
    MealTime.SARAPAN -> Icons.Outlined.WbTwilight
    MealTime.MAKAN_SIANG -> Icons.Outlined.WbSunny
    MealTime.MAKAN_MALAM -> Icons.Outlined.NightsStay
    MealTime.CAMILAN -> Icons.Outlined.Cookie
}

// =====================================================================
// KOMPONEN KECIL
// =====================================================================

@Composable
fun RequiredFieldLabel(text: String, required: Boolean = true) {
    Text(
        text = buildAnnotatedString {
            append(text)
            if (required) {
                withStyle(SpanStyle(color = StitchColors.Error, fontWeight = FontWeight.Bold)) {
                    append(" *")
                }
            } else {
                withStyle(SpanStyle(color = StitchColors.TextSecondary, fontWeight = FontWeight.Normal)) {
                    append(" (opsional)")
                }
            }
        },
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = StitchColors.TextPrimary,
    )
}

/** Kotak ikon persegi membulat, dipakai di header kartu. */
@Composable
fun IconTile(
    icon: ImageVector,
    background: Color,
    tint: Color,
    size: Int = 38,
    iconSize: Int = 20,
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize.dp))
    }
}

// =====================================================================
// KARTU RINGKASAN (HERO)
// =====================================================================

@Composable
fun StitchSummaryCard(summary: NutriSummary, consumedGroups: Set<FoodGroup>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(StitchColors.Primary)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Judul + badge status
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Hari ini", fontSize = 12.sp, color = StitchColors.OnHeroMuted)
            Text(
                text = "Ringkasan Gizi Harian",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = StitchColors.OnPrimary,
            )
            Spacer(Modifier.height(6.dp))
            StatusBadge(isDiverse = summary.isDiverse, label = summary.diversityStatus)
        }

        // 3 metrik
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HeroMetric("Catatan", "${summary.totalRecords} Makanan", Modifier.weight(1f))
            HeroMetric("Kelompok", "${summary.distinctGroupsCount} / 5 Jenis", Modifier.weight(1f))
            HeroMetric(
                "Total Berat",
                NutriTrackLogic.formatGram(summary.totalGrams),
                Modifier.weight(1f),
            )
        }

        // Indikator Isi Piringku
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Isi Piringku", fontSize = 12.sp, color = StitchColors.OnHeroMuted)
                Text("target minimal 3 jenis", fontSize = 12.sp, color = StitchColors.OnHeroMuted)
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                FoodGroup.entries.forEach { group ->
                    PlateIndicator(
                        group = group,
                        consumed = group in consumedGroups,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Tips edukatif
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(StitchColors.Surface)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            IconTile(
                icon = Icons.Outlined.Lightbulb,
                background = StitchColors.WarningSoft,
                tint = StitchColors.WarningIcon,
                size = 30,
                iconSize = 17,
            )
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = StitchColors.TextPrimary)) {
                        append("Tips: ")
                    }
                    append(summary.educationalMessage)
                },
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = StitchColors.TextSecondary,
            )
        }
    }
}

@Composable
private fun StatusBadge(isDiverse: Boolean, label: String) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(StitchColors.Surface)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (isDiverse) StitchColors.Success else StitchColors.Warning),
        )
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isDiverse) StitchColors.OnSuccessSoft else StitchColors.OnWarningSoft,
        )
    }
}

@Composable
private fun HeroMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(14.dp))
            .background(StitchColors.HeroTile)
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Text(label, fontSize = 11.sp, color = StitchColors.OnHeroMuted)
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = StitchColors.OnPrimary,
        )
    }
}

@Composable
private fun PlateIndicator(group: FoodGroup, consumed: Boolean, modifier: Modifier = Modifier) {
    val style = group.style()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier,
    ) {
        Box(modifier = Modifier.size(50.dp)) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .align(Alignment.Center)
                    .then(
                        if (consumed) {
                            Modifier
                        } else {
                            Modifier.drawBehind {
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.4f),
                                    style = Stroke(
                                        width = 1.5.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f),
                                    ),
                                    cornerRadius = CornerRadius(size.width / 2),
                                )
                            }
                        },
                    )
                    .clip(CircleShape)
                    .background(if (consumed) StitchColors.Surface else StitchColors.HeroTile),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = style.emoji,
                    fontSize = 20.sp,
                    modifier = Modifier.alpha(if (consumed) 1f else 0.45f),
                )
            }
            if (consumed) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(StitchColors.Success)
                        .border(2.dp, StitchColors.Primary, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "${group.label} sudah dikonsumsi",
                        tint = Color.White,
                        modifier = Modifier.size(11.dp),
                    )
                }
            }
        }
        Text(
            text = style.shortLabel,
            fontSize = 11.sp,
            fontWeight = if (consumed) FontWeight.SemiBold else FontWeight.Normal,
            color = if (consumed) StitchColors.OnPrimary else StitchColors.OnHeroMuted,
        )
    }
}

// =====================================================================
// RINCIAN PER KELOMPOK PANGAN (bar per kelompok)
// =====================================================================

@Composable
fun GroupBreakdownCard(stats: List<GroupStat>) {
    val top = stats.filter { it.grams > 0.0 }.maxByOrNull { it.grams }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = StitchColors.Surface,
        border = BorderStroke(1.dp, StitchColors.Border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Rincian per Kelompok Pangan",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = StitchColors.TextPrimary,
                )
                Text(
                    text = if (top == null) {
                        "Bar terisi sesuai berat (gram) tiap kelompok"
                    } else {
                        "Paling banyak (berat): ${top.group.label}"
                    },
                    fontSize = 12.sp,
                    color = StitchColors.TextSecondary,
                )
            }
            stats.forEach { stat -> GroupStatRow(stat) }
        }
    }
}

@Composable
private fun GroupStatRow(stat: GroupStat) {
    val style = stat.group.style()
    val filled = stat.count > 0
    val animatedShare by animateFloatAsState(
        targetValue = stat.share,
        animationSpec = tween(durationMillis = 500),
        label = "share-${stat.group.name}",
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (filled) style.softColor else StitchColors.NeutralChip),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = style.emoji,
                fontSize = 18.sp,
                modifier = Modifier.alpha(if (filled) 1f else 0.4f),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stat.group.label,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (filled) StitchColors.TextPrimary else StitchColors.TextSecondary,
                )
                Text(
                    text = if (filled) {
                        NutriTrackLogic.formatGram(stat.grams)
                    } else {
                        "—"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (filled) style.textColor else StitchColors.TextSecondary,
                )
            }
            // Bar proporsi berat
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(StitchColors.NeutralChip),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedShare.coerceIn(0f, 1f))
                        .clip(CircleShape)
                        .background(style.accentColor),
                )
            }
            Text(
                text = if (filled) {
                    "ada di ${stat.count} catatan · ${(stat.share * 100).toInt()}% dari total berat"
                } else {
                    "Belum dicatat hari ini"
                },
                fontSize = 11.sp,
                color = StitchColors.TextSecondary,
            )
        }
    }
}

// =====================================================================
// PILIHAN DI FORM
// =====================================================================

@Composable
fun MealTimeOption(meal: MealTime, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) StitchColors.Primary else StitchColors.Surface,
        border = BorderStroke(1.dp, if (selected) StitchColors.Primary else StitchColors.Border),
        modifier = modifier.fillMaxHeight(),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = meal.icon(),
                contentDescription = null,
                tint = if (selected) StitchColors.OnPrimary else StitchColors.TextTertiary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = meal.label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (selected) StitchColors.OnPrimary else StitchColors.TextTertiary,
                lineHeight = 13.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
    }
}

@Composable
fun FoodGroupChip(group: FoodGroup, selected: Boolean, onClick: () -> Unit) {
    val style = group.style()
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) style.softColor else StitchColors.Surface,
        border = BorderStroke(1.5.dp, if (selected) style.accentColor else StitchColors.Border),
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(style.softColor),
                contentAlignment = Alignment.Center,
            ) {
                Text(style.emoji, fontSize = 13.sp)
            }
            Text(
                text = group.label,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) style.textColor else StitchColors.TextTertiary,
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = style.textColor,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}

// =====================================================================
// RIWAYAT
// =====================================================================

@Composable
fun StitchHistoryItemCard(record: FoodRecord, onDelete: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = StitchColors.Surface,
        border = BorderStroke(1.dp, StitchColors.Border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            // Ikon waktu makan
            IconTile(
                icon = record.mealTime.icon(),
                background = StitchColors.PrimarySoft,
                tint = StitchColors.Primary,
                size = 46,
                iconSize = 22,
            )

            // Detail
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = record.foodName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StitchColors.TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = NutriTrackLogic.formatGram(record.totalGrams),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StitchColors.TextTertiary,
                    )
                }
                Text(
                    text = "${record.mealTime.label} · ${record.timestamp}",
                    fontSize = 12.sp,
                    color = StitchColors.TextSecondary,
                    modifier = Modifier.padding(top = 2.dp),
                )
                // Chip tiap komponen: 🍚 Karbo 1.0 · 🥜 Nabati 0.5 · ...
                FlowRow(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    record.components.forEach { component ->
                        val style = component.group.style()
                        SmallTag(
                            text = "${style.emoji} ${style.shortLabel} ${NutriTrackLogic.formatGram(component.grams)}",
                            background = style.softColor,
                            textColor = style.textColor,
                        )
                    }
                }
                if (record.notes.isNotEmpty()) {
                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = null,
                            tint = StitchColors.TextSecondary,
                            modifier = Modifier
                                .size(14.dp)
                                .padding(top = 1.dp),
                        )
                        Text(
                            text = record.notes,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = StitchColors.TextSecondary,
                        )
                    }
                }
            }

            // Tombol hapus
            Surface(
                onClick = onDelete,
                shape = RoundedCornerShape(10.dp),
                color = StitchColors.Background,
                modifier = Modifier.size(34.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Hapus Catatan",
                        tint = StitchColors.TextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallTag(text: String, background: Color, textColor: Color) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = textColor,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Composable
fun StitchEmptyStateCard() {
    val dashColor = StitchColors.BorderDashed
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(StitchColors.Surface, RoundedCornerShape(20.dp))
            .drawBehind {
                drawRoundRect(
                    color = dashColor,
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f),
                    ),
                    cornerRadius = CornerRadius(20.dp.toPx()),
                )
            }
            .padding(horizontal = 24.dp, vertical = 28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(StitchColors.PrimarySoft),
                contentAlignment = Alignment.Center,
            ) {
                Text("🥗", fontSize = 28.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Belum Ada Catatan Makanan",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = StitchColors.TextPrimary,
            )
            Text(
                text = "Isi formulir di atas untuk mulai memantau keragaman pangan dan kualitas gizi harian Anda.",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = StitchColors.TextSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}
