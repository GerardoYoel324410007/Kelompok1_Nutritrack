# Dokumentasi Lengkap Kode Proyek NutriTrack (Kelompok 1)

Dokumen ini berisi seluruh kode sumber dari proyek Android **NutriTrack**, aplikasi Edukasi Gizi Seimbang & Keragaman Pangan berbasis Jetpack Compose yang telah direfaktorisasi dengan standar UI/UX profesional (Material Icons, Ukuran Rumah Tangga/URT, Color-Coding Kelompok Pangan, dan Progress Bar Keragaman Gizi).

---

## 🗂️ Daftar Berkas Kode

1. [`MainActivity.kt`](#1-mainactivitykt)
2. [`Stitchcolors.kt`](#2-stitchcolorskt)
3. [`Foodrecord.kt`](#3-foodrecordkt)
4. [`Nutritracklogic.kt`](#4-nutritracklogick)
5. [`Components.kt`](#5-componentskt)
6. [`Nutritrackscreen.kt`](#6-nutritrackscreenkt)
7. [`AndroidManifest.xml`](#7-androidmanifestxml)

---

### 1. `MainActivity.kt`
> **Fungsi**: Entry point aplikasi `ComponentActivity` dan konfigurasi `MaterialTheme` menggunakan skema warna `NutriTrackColorScheme`.

`app/src/main/java/com/example/kelompok1_nutritrack/MainActivity.kt`
```kotlin
package com.example.kelompok1_nutritrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme

private val NutriTrackColorScheme = lightColorScheme(
    primary = StitchColors.Primary,
    onPrimary = StitchColors.OnPrimary,
    secondary = StitchColors.Secondary,
    tertiary = StitchColors.Tertiary,
    background = StitchColors.Surface,
    surface = StitchColors.Surface,
    error = StitchColors.Error
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = NutriTrackColorScheme) {
                NutriTrackScreen()
            }
        }
    }
}
```

---

### 2. `Stitchcolors.kt`
> **Fungsi**: Definisi palet warna konsisten berdasarkan desain Stitch Tailwind serta warna tematik (*semantic colors*) untuk 5 kelompok pangan.

`app/src/main/java/com/example/kelompok1_nutritrack/Stitchcolors.kt`
```kotlin
package com.example.kelompok1_nutritrack

import androidx.compose.ui.graphics.Color

// --- PALET WARNA DARI DESAIN STITCH TAILWIND ---
object StitchColors {
    val Primary = Color(0xFF005331)
    val OnPrimary = Color(0xFFFFFFFF)
    val PrimaryFixed = Color(0xFFA4F4C1)
    val OnPrimaryFixedVariant = Color(0xFF005230)
    val Secondary = Color(0xFF4F6354)
    val SecondaryContainer = Color(0xFFCFE5D2)
    val OnSecondaryContainer = Color(0xFF384B3D)
    val Tertiary = Color(0xFF6A3E00)
    val TertiaryFixed = Color(0xFFFFDCBC)
    val OnTertiaryFixed = Color(0xFF2C1700)
    val Error = Color(0xFFBA1A1A)
    val ErrorContainer = Color(0xFFFFDAD6)
    val OnErrorContainer = Color(0xFF93000A)
    val Surface = Color(0xFFF4FBF3)
    val SurfaceContainerLow = Color(0xFFEEF6ED)
    val SurfaceContainerLowest = Color(0xFFFFFFFF)
    val SurfaceContainer = Color(0xFFE8F0E7)
    val SurfaceVariant = Color(0xFFDDE5DC)
    val OnSurface = Color(0xFF161D18)
    val OnSurfaceVariant = Color(0xFF3F4942)
    val Outline = Color(0xFF6F7A71)
    val OutlineVariant = Color(0xFFBFC9BF)

    // --- WARNA KHUSUS KELOMPOK PANGAN ---
    val CarbColor = Color(0xFFD97706)
    val CarbContainer = Color(0xFFFEF3C7)
    val OnCarbContainer = Color(0xFF78350F)

    val AnimalProteinColor = Color(0xFFDC2626)
    val AnimalProteinContainer = Color(0xFFFEE2E2)
    val OnAnimalProteinContainer = Color(0xFF7F1D1D)

    val PlantProteinColor = Color(0xFFB45309)
    val PlantProteinContainer = Color(0xFFFFEDD5)
    val OnPlantProteinContainer = Color(0xFF7C2D12)

    val VeggieColor = Color(0xFF059669)
    val VeggieContainer = Color(0xFFD1FAE5)
    val OnVeggieContainer = Color(0xFF065F46)

    val FruitColor = Color(0xFFDB2777)
    val FruitContainer = Color(0xFFFCE7F3)
    val OnFruitContainer = Color(0xFF831843)
}
```

---

### 3. `Foodrecord.kt`
> **Fungsi**: Model data `FoodRecord`, Enum `MealTime`, Enum `FoodGroup`, Enum `PortionUnit` (Ukuran Rumah Tangga - URT), serta pencetak ID & timestamp otomatis.

`app/src/main/java/com/example/kelompok1_nutritrack/Foodrecord.kt`
```kotlin
package com.example.kelompok1_nutritrack

import android.icu.util.Calendar
import android.text.format.DateFormat

enum class MealTime(val label: String) {
    SARAPAN("Sarapan"),
    MAKAN_SIANG("Makan Siang"),
    MAKAN_MALAM("Makan Malam"),
    CAMILAN("Camilan")
}

enum class FoodGroup(val label: String) {
    KARBOHIDRAT("Karbohidrat"),
    PROTEIN_HEWANI("Protein Hewani"),
    PROTEIN_NABATI("Protein Nabati"),
    SAYURAN("Sayur-sayuran"),
    BUAH("Buah-buahan")
}

enum class PortionUnit(val label: String, val shortLabel: String) {
    PORSI("Porsi Standar", "Porsi"),
    PIRING("Piring", "Piring"),
    POTONG("Potong Sedang", "Potong"),
    MANGKOK("Mangkok", "Mangkok"),
    BUAH("Buah / Biji", "Buah"),
    GRAM("Gram (g)", "g")
}

// ID otomatis bertambah 1, 2, 3, ... (pengganti System.currentTimeMillis)
private var idCounter = 0L
private fun nextId(): Long = ++idCounter

// Jam saat ini, contoh: "08:30 WIB" (tanpa API Java)
private fun currentTimeLabel(): String {
    val millis = Calendar.getInstance().timeInMillis
    return "${DateFormat.format("HH:mm", millis)} WIB"
}

data class FoodRecord(
    val id: Long = nextId(),
    val mealTime: MealTime,      // 1. Waktu makan
    val foodName: String,        // 2. Nama makanan
    val foodGroup: FoodGroup,    // 3. Kelompok makanan
    val portion: Double,         // 4. Jumlah porsi sederhana (Numerik)
    val portionUnit: PortionUnit = PortionUnit.PORSI, // 4b. Satuan URT
    val notes: String,           // 5. Catatan
    val timestamp: String = currentTimeLabel()
)
```

---

### 4. `Nutritracklogic.kt`
> **Fungsi**: Logika bisnis validasi input porsi & nama makanan serta kalkulasi ringkasan gizi harian, progress bar keragaman, dan rincian porsi per kelompok.

`app/src/main/java/com/example/kelompok1_nutritrack/Nutritracklogic.kt`
```kotlin
package com.example.kelompok1_nutritrack

import kotlin.math.roundToInt

data class NutriSummary(
    val totalRecords: Int,
    val distinctGroupsCount: Int,
    val totalPortions: Double,
    val diversityStatus: String,
    val educationalMessage: String,
    val isDiverse: Boolean,
    val progressPercentage: Float = distinctGroupsCount / 5.0f,
    val groupBreakdown: Map<FoodGroup, Double> = emptyMap()
)

object NutriTrackLogic {

    // Pengganti String.format(Locale.US, "%.1f", value): satu angka desimal, contoh 1.5
    fun formatPorsi(value: Double): String =
        ((value * 10).roundToInt() / 10.0).toString()

    fun validateInput(foodName: String, portionText: String): String? {
        if (foodName.trim().isEmpty()) {
            return "Nama makanan tidak boleh kosong."
        }
        if (portionText.trim().isEmpty()) {
            return "Jumlah porsi wajib diisi."
        }

        val portion = portionText.trim().replace(",", ".").toDoubleOrNull()
            ?: return "Jumlah porsi harus berupa angka yang valid (contoh: 1.0 atau 1.5)."

        if (portion <= 0.0) {
            return "Jumlah porsi harus lebih besar dari 0."
        }
        if (portion > 10.0) {
            return "Jumlah porsi tidak wajar (maksimal 10 porsi)."
        }

        return null
    }

    fun calculateSummary(records: List<FoodRecord>): NutriSummary {
        val totalRecords = records.size
        val distinctGroupsCount = records.map { it.foodGroup }.distinct().size
        val totalPortions = records.sumOf { it.portion }
        val progressPercentage = (distinctGroupsCount / 5.0f).coerceIn(0f, 1f)

        // Rincian Porsi per Kelompok Pangan
        val groupBreakdown = records
            .groupBy { it.foodGroup }
            .mapValues { entry -> entry.value.sumOf { it.portion } }

        val isDiverse = distinctGroupsCount >= 3
        val diversityStatus = if (isDiverse) "Cukup Bervariasi" else "Belum Bervariasi"

        val educationalMessage = when {
            totalRecords == 0 -> "Coba tambahkan variasi sayuran hijau, lauk protein, atau buah segar untuk melengkapi piring gizi seimbang hari ini!"
            !isDiverse -> "Baru mencakup $distinctGroupsCount dari 5 jenis pangan. Coba tambahkan variasi sayuran hijau atau buah segar untuk melengkapi piring gizi seimbang hari ini!"
            distinctGroupsCount < 5 -> "Bagus! Terpenuhi $distinctGroupsCount dari 5 kelompok pangan. Tambahkan kelompok yang belum ada untuk mencapai gizi sempurna!"
            else -> "Hebat! Piring gizi seimbang harianmu sudah lengkap mencakup 5 jenis kelompok pangan."
        }

        return NutriSummary(
            totalRecords = totalRecords,
            distinctGroupsCount = distinctGroupsCount,
            totalPortions = totalPortions,
            diversityStatus = diversityStatus,
            educationalMessage = educationalMessage,
            isDiverse = isDiverse,
            progressPercentage = progressPercentage,
            groupBreakdown = groupBreakdown
        )
    }
}
```

---

### 5. `Components.kt`
> **Fungsi**: Komponen-komponen kustom UI reusable (Summary Card dengan Progress Bar & Group Breakdown, Item History Card dengan Warna Khusus per Kelompok, Empty State Card dengan Vector Icons).

`app/src/main/java/com/example/kelompok1_nutritrack/Components.kt`
```kotlin
package com.example.kelompok1_nutritrack

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun getFoodGroupColors(group: FoodGroup): Triple<Color, Color, Color> = when (group) {
    FoodGroup.KARBOHIDRAT -> Triple(StitchColors.CarbColor, StitchColors.CarbContainer, StitchColors.OnCarbContainer)
    FoodGroup.PROTEIN_HEWANI -> Triple(StitchColors.AnimalProteinColor, StitchColors.AnimalProteinContainer, StitchColors.OnAnimalProteinContainer)
    FoodGroup.PROTEIN_NABATI -> Triple(StitchColors.PlantProteinColor, StitchColors.PlantProteinContainer, StitchColors.OnPlantProteinContainer)
    FoodGroup.SAYURAN -> Triple(StitchColors.VeggieColor, StitchColors.VeggieContainer, StitchColors.OnVeggieContainer)
    FoodGroup.BUAH -> Triple(StitchColors.FruitColor, StitchColors.FruitContainer, StitchColors.OnFruitContainer)
}

@Composable
fun RequiredFieldLabel(text: String) {
    Text(
        text = buildAnnotatedString {
            append("$text ")
            withStyle(SpanStyle(color = StitchColors.Error, fontWeight = FontWeight.Bold)) {
                append("*")
            }
        },
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = StitchColors.OnSurface
    )
}

@Composable
fun StitchSummaryCard(summary: NutriSummary) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = StitchColors.SurfaceContainerLowest),
        border = BorderStroke(1.dp, StitchColors.OutlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row dengan Material Vector Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Ringkasan Gizi",
                        tint = StitchColors.Primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Ringkasan Gizi Harian",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StitchColors.OnSurface
                    )
                }
                // Status Pill Badge ('Belum Bervariasi' vs 'Cukup Bervariasi')
                Surface(
                    shape = CircleShape,
                    color = if (summary.isDiverse) StitchColors.PrimaryFixed else StitchColors.TertiaryFixed
                ) {
                    Text(
                        text = summary.diversityStatus,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (summary.isDiverse) StitchColors.OnPrimaryFixedVariant else StitchColors.OnTertiaryFixed,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Progress Bar Kelengkapan Keragaman Pangan (0% - 100%)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Progres Keragaman Pangan (Isi Piringku)",
                        fontSize = 12.sp,
                        color = StitchColors.OnSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${(summary.progressPercentage * 100).toInt()}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = StitchColors.Primary
                    )
                }
                LinearProgressIndicator(
                    progress = { summary.progressPercentage },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = StitchColors.Primary,
                    trackColor = StitchColors.SurfaceContainer
                )
            }

            // 3-Column Metrics Grid
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StitchColors.SurfaceContainerLow.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Catatan", fontSize = 12.sp, color = StitchColors.OnSurfaceVariant)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${summary.totalRecords} Makanan",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StitchColors.OnSurface
                        )
                    }

                    VerticalDivider(
                        color = StitchColors.OutlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxHeight()
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Kelompok", fontSize = 12.sp, color = StitchColors.OnSurfaceVariant)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${summary.distinctGroupsCount} / 5 Jenis",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StitchColors.Primary
                        )
                    }

                    VerticalDivider(
                        color = StitchColors.OutlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxHeight()
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Total Porsi", fontSize = 12.sp, color = StitchColors.OnSurfaceVariant)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${NutriTrackLogic.formatPorsi(summary.totalPortions)} Porsi",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StitchColors.OnSurface
                        )
                    }
                }
            }

            // Breakdown Distribusi Porsi per Kelompok Pangan
            if (summary.groupBreakdown.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Rincian Terkonsumsi Hari Ini:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = StitchColors.OnSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        summary.groupBreakdown.forEach { (group, totalPortion) ->
                            val (_, containerColor, contentColor) = getFoodGroupColors(group)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = containerColor
                            ) {
                                Text(
                                    text = "${group.label}: ${NutriTrackLogic.formatPorsi(totalPortion)}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = contentColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = StitchColors.OutlineVariant.copy(alpha = 0.4f))

            // Educational Insight Tip dengan Vector Icon
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Tips Edukasi",
                    tint = StitchColors.Secondary,
                    modifier = Modifier
                        .size(18.dp)
                        .padding(top = 1.dp)
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                fontWeight = FontWeight.SemiBold,
                                color = StitchColors.OnSurface
                            )
                        ) {
                            append("Tips: ")
                        }
                        append(summary.educationalMessage)
                    },
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = StitchColors.OnSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun StitchHistoryItemCard(record: FoodRecord, onDelete: () -> Unit) {
    val (_, groupContainerColor, groupContentColor) = getFoodGroupColors(record.foodGroup)

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = StitchColors.SurfaceContainerLowest),
        border = BorderStroke(1.dp, StitchColors.OutlineVariant.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Waktu",
                            tint = StitchColors.OnSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = record.timestamp,
                            fontSize = 12.sp,
                            color = StitchColors.OnSurfaceVariant
                        )
                    }
                    Text(
                        text = record.foodName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StitchColors.OnSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = StitchColors.SecondaryContainer
                    ) {
                        Text(
                            text = "${NutriTrackLogic.formatPorsi(record.portion)} ${record.portionUnit.shortLabel}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StitchColors.OnSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus Catatan",
                            tint = StitchColors.OnSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Badges untuk Waktu Makan & Kelompok Makanan dengan Kode Warna Khusus
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = StitchColors.SurfaceContainer
                ) {
                    Text(
                        text = record.mealTime.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = StitchColors.OnSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = groupContainerColor
                ) {
                    Text(
                        text = record.foodGroup.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = groupContentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (record.notes.isNotEmpty()) {
                Text(
                    text = "\"${record.notes}\"",
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Italic,
                    color = StitchColors.OnSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun StitchEmptyStateCard() {
    val dashColor = StitchColors.OutlineVariant
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = StitchColors.SurfaceContainerLowest.copy(alpha = 0.5f),
                shape = RoundedCornerShape(16.dp)
            )
            .drawBehind {
                drawRoundRect(
                    color = dashColor,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                    ),
                    cornerRadius = CornerRadius(16.dp.toPx())
                )
            }
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = StitchColors.SurfaceContainer,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Belum ada makanan",
                        tint = StitchColors.Primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Belum Ada Catatan Makanan",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = StitchColors.OnSurface
            )
            Text(
                text = "Isi formulir di atas untuk mulai memantau keragaman pangan dan kualitas gizi harian Anda.",
                fontSize = 12.sp,
                color = StitchColors.OnSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}
```

---

### 5. `Nutritrackscreen.kt`
> **Fungsi**: Halaman utama antarmuka pengguna (Scaffold, TopAppBar, Banner Disclaimer, Form Input dengan Pilihan Satuan URT, Ringkasan Gizi dengan Progress Bar, dan Riwayat Makan).

`app/src/main/java/com/example/kelompok1_nutritrack/Nutritrackscreen.kt`
```kotlin
package com.example.kelompok1_nutritrack

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NutriTrackScreen() {
    // State Daftar Sementara (Syarat 6.3)
    val foodRecords = remember { mutableStateListOf<FoodRecord>() }

    // State Form Input
    var selectedMealTime by remember { mutableStateOf(MealTime.SARAPAN) }
    var foodNameInput by remember { mutableStateOf("") }
    var selectedFoodGroup by remember { mutableStateOf(FoodGroup.KARBOHIDRAT) }
    var portionInput by remember { mutableStateOf("1.0") }
    var selectedPortionUnit by remember { mutableStateOf(PortionUnit.PORSI) }
    var notesInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val summary = NutriTrackLogic.calculateSummary(foodRecords)

    fun resetForm() {
        selectedMealTime = MealTime.SARAPAN
        foodNameInput = ""
        selectedFoodGroup = FoodGroup.KARBOHIDRAT
        portionInput = "1.0"
        selectedPortionUnit = PortionUnit.PORSI
        notesInput = ""
        errorMessage = null
    }

    Scaffold(
        containerColor = StitchColors.SurfaceContainerLow,
        topBar = {
            Surface(
                color = StitchColors.Surface,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "NutriTrack Logo",
                            tint = StitchColors.Primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = "NutriTrack",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StitchColors.OnSurface
                            )
                            Text(
                                text = "Edukasi Gizi Seimbang & Keragaman Pangan",
                                fontSize = 12.sp,
                                color = StitchColors.OnSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = { /* Menu opsional */ }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu Lainnya",
                            tint = StitchColors.OnSurface
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
        ) {
            // Safety & Ethics Disclaimer Banner
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = StitchColors.SurfaceVariant.copy(alpha = 0.5f)
                    ),
                    border = BorderStroke(1.dp, StitchColors.OutlineVariant.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Info",
                            tint = StitchColors.Primary,
                            modifier = Modifier
                                .size(20.dp)
                                .padding(top = 2.dp)
                        )
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        fontWeight = FontWeight.SemiBold,
                                        color = StitchColors.OnSurface
                                    )
                                ) {
                                    append("Catatan: ")
                                }
                                append("Indikator hanya bersifat edukatif dan refleksi diri, bukan penilaian klinis atau diagnosis status gizi.")
                            },
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = StitchColors.OnSurfaceVariant
                        )
                    }
                }
            }

            // Daily Nutrition Summary Card
            item {
                StitchSummaryCard(summary = summary)
            }

            // Food Input Form Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = StitchColors.SurfaceContainerLowest),
                    border = BorderStroke(1.dp, StitchColors.OutlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Header Form
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Tambah Catatan",
                                    tint = StitchColors.Primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Tambah Catatan Makanan",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = StitchColors.OnSurface
                                )
                            }
                            HorizontalDivider(color = StitchColors.OutlineVariant.copy(alpha = 0.3f))
                        }

                        // Input 1: Waktu Makan (Chips)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "1. Waktu Makan:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = StitchColors.OnSurface
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MealTime.entries.forEach { meal ->
                                    val isSelected = selectedMealTime == meal
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isSelected) StitchColors.Primary else Color.Transparent,
                                        border = if (isSelected) null else BorderStroke(1.dp, StitchColors.OutlineVariant),
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable { selectedMealTime = meal }
                                    ) {
                                        Text(
                                            text = meal.label,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (isSelected) StitchColors.OnPrimary else StitchColors.Secondary,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Input 2: Nama Makanan (OutlinedTextField)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            RequiredFieldLabel("2. Nama Makanan")
                            OutlinedTextField(
                                value = foodNameInput,
                                onValueChange = {
                                    foodNameInput = it
                                    errorMessage = null
                                },
                                placeholder = {
                                    Text(
                                        "Contoh: Nasi Merah, Dada Ayam, Bayam",
                                        fontSize = 13.sp,
                                        color = StitchColors.Outline
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = StitchColors.Primary,
                                    unfocusedBorderColor = StitchColors.OutlineVariant,
                                    focusedContainerColor = StitchColors.SurfaceContainerLowest,
                                    unfocusedContainerColor = StitchColors.SurfaceContainerLowest
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Input 3: Kelompok Makanan (Visual Distingsi Warna Khusus per Kelompok)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            RequiredFieldLabel("3. Kelompok Makanan")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FoodGroup.entries.forEach { group ->
                                    val isSelected = selectedFoodGroup == group
                                    val (_, groupContainerColor, groupContentColor) = getFoodGroupColors(group)

                                    Surface(
                                        shape = CircleShape,
                                        color = if (isSelected) groupContainerColor else Color.Transparent,
                                        border = if (isSelected) BorderStroke(1.5.dp, groupContentColor) else BorderStroke(1.dp, StitchColors.OutlineVariant),
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable { selectedFoodGroup = group }
                                    ) {
                                        Text(
                                            text = group.label,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) groupContentColor else StitchColors.Secondary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Input 4: Jumlah Porsi Sederhana & Ukuran Rumah Tangga (URT)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            RequiredFieldLabel("4. Takaran Porsi & Satuan (URT)")
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = StitchColors.SurfaceContainerLow,
                                border = BorderStroke(1.dp, StitchColors.OutlineVariant.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Jumlah Porsi",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = StitchColors.OnSurface
                                            )
                                            Text(
                                                text = "Ketik angka atau gunakan tombol - / +",
                                                fontSize = 11.sp,
                                                color = StitchColors.OnSurfaceVariant
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            FilledIconButton(
                                                onClick = {
                                                    val current = portionInput.replace(",", ".").toDoubleOrNull() ?: 1.0
                                                    val next = (current - 0.5).coerceAtLeast(0.5)
                                                    portionInput = NutriTrackLogic.formatPorsi(next)
                                                    errorMessage = null
                                                },
                                                modifier = Modifier.size(34.dp),
                                                colors = IconButtonDefaults.filledIconButtonColors(
                                                    containerColor = StitchColors.SurfaceContainerLowest,
                                                    contentColor = StitchColors.OnSurface
                                                )
                                            ) {
                                                Text("−", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                            }

                                            OutlinedTextField(
                                                value = portionInput,
                                                onValueChange = {
                                                    portionInput = it
                                                    errorMessage = null
                                                },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                                textStyle = LocalTextStyle.current.copy(
                                                    textAlign = TextAlign.Center,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 14.sp
                                                ),
                                                shape = RoundedCornerShape(10.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedContainerColor = StitchColors.SurfaceContainerLowest,
                                                    unfocusedContainerColor = StitchColors.SurfaceContainerLowest,
                                                    focusedBorderColor = StitchColors.Primary,
                                                    unfocusedBorderColor = StitchColors.OutlineVariant
                                                ),
                                                modifier = Modifier.width(76.dp)
                                            )

                                            FilledIconButton(
                                                onClick = {
                                                    val current = portionInput.replace(",", ".").toDoubleOrNull() ?: 0.5
                                                    val next = (current + 0.5).coerceAtMost(10.0)
                                                    portionInput = NutriTrackLogic.formatPorsi(next)
                                                    errorMessage = null
                                                },
                                                modifier = Modifier.size(34.dp),
                                                colors = IconButtonDefaults.filledIconButtonColors(
                                                    containerColor = StitchColors.SurfaceContainerLowest,
                                                    contentColor = StitchColors.OnSurface
                                                )
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = "Tambah Porsi",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Pilihan Satuan Ukuran Rumah Tangga (URT)
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "Satuan Ukuran Rumah Tangga (URT):",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = StitchColors.OnSurfaceVariant
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            PortionUnit.entries.forEach { unit ->
                                                val isUnitSelected = selectedPortionUnit == unit
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (isUnitSelected) StitchColors.PrimaryFixed else StitchColors.SurfaceContainerLowest,
                                                    border = BorderStroke(1.dp, if (isUnitSelected) StitchColors.Primary else StitchColors.OutlineVariant.copy(alpha = 0.5f)),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable { selectedPortionUnit = unit }
                                                ) {
                                                    Text(
                                                        text = unit.label,
                                                        fontSize = 11.sp,
                                                        fontWeight = if (isUnitSelected) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (isUnitSelected) StitchColors.OnPrimaryFixedVariant else StitchColors.OnSurfaceVariant,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Input 5: Catatan Opsional
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "5. Catatan (Opsional)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = StitchColors.OnSurface
                            )
                            OutlinedTextField(
                                value = notesInput,
                                onValueChange = { notesInput = it },
                                placeholder = {
                                    Text(
                                        "Contoh: Tanpa santan / dikukus / bumbu ringan",
                                        fontSize = 13.sp,
                                        color = StitchColors.Outline
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = StitchColors.Primary,
                                    unfocusedBorderColor = StitchColors.OutlineVariant,
                                    focusedContainerColor = StitchColors.SurfaceContainerLowest,
                                    unfocusedContainerColor = StitchColors.SurfaceContainerLowest
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Kotak Pesan Validasi Error
                        if (errorMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = StitchColors.ErrorContainer.copy(alpha = 0.7f),
                                border = BorderStroke(1.dp, StitchColors.Error.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "Error",
                                        tint = StitchColors.Error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = errorMessage!!,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = StitchColors.OnErrorContainer
                                    )
                                }
                            }
                        }

                        // Baris Tombol Aksi: RESET & TAMBAH
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { resetForm() },
                                shape = CircleShape,
                                border = BorderStroke(1.dp, StitchColors.Outline),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = StitchColors.Secondary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Reset",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("RESET", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            }

                            Button(
                                onClick = {
                                    val validationError = NutriTrackLogic.validateInput(
                                        foodName = foodNameInput,
                                        portionText = portionInput
                                    )
                                    if (validationError != null) {
                                        errorMessage = validationError
                                    } else {
                                        val validPortion = portionInput.trim().replace(",", ".").toDouble()
                                        val newRecord = FoodRecord(
                                            mealTime = selectedMealTime,
                                            foodName = foodNameInput.trim(),
                                            foodGroup = selectedFoodGroup,
                                            portion = validPortion,
                                            portionUnit = selectedPortionUnit,
                                            notes = notesInput.trim()
                                        )
                                        foodRecords.add(0, newRecord)
                                        resetForm()
                                    }
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StitchColors.Primary,
                                    contentColor = StitchColors.OnPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Tambah",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("TAMBAH", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            // Header Daftar Riwayat Makan Hari Ini
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Riwayat Makan Hari Ini",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = StitchColors.OnSurface
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (foodRecords.isEmpty()) StitchColors.SurfaceVariant else StitchColors.PrimaryFixed
                        ) {
                            Text(
                                text = "${foodRecords.size}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (foodRecords.isEmpty()) StitchColors.OnSurfaceVariant else StitchColors.OnPrimaryFixedVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // Empty State atau Populated List
            if (foodRecords.isEmpty()) {
                item {
                    StitchEmptyStateCard()
                }
            } else {
                items(foodRecords, key = { it.id }) { record ->
                    StitchHistoryItemCard(
                        record = record,
                        onDelete = { foodRecords.remove(record) }
                    )
                }
            }
        }
    }
}
```

---

### 7. `AndroidManifest.xml`
> **Fungsi**: Konfigurasi manifest aplikasi Android.

`app/src/main/AndroidManifest.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <application
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.Kelompok1_Nutritrack">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />

                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
```
