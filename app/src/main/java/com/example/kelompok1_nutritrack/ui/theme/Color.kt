package com.example.kelompok1_nutritrack.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// =====================================================================
// Design tokens — diambil langsung dari desain SVG folder "Untitled (1)"
// (Beranda, Catat Makanan Baru, Detail Konsumsi, Riwayat Makan)
// =====================================================================

// Core Surfaces & Ink
val CanvasBg = Color(0xFFF5F6F8)        // latar kanvas semua layar
val SurfaceWhite = Color(0xFFFFFFFF)
val SurfaceMuted = Color(0xFFE8ECE6)    // garis / track netral
val NeutralChip = Color(0xFFF2F4F3)     // lingkaran ikon non-aktif, tombol minus, tombol edit swipe
val HighlightFill = Color(0xFFEBF9E3)   // mint — kartu info, chip, badge

val PrimaryInk = Color(0xFF1E241C)
val SecondaryText = Color(0xFF666E64)
val MutedOnCanvas = Color(0xFF5A6358)

// Brand Greens
val BrandGreen = Color(0xFF277D1D)       // tombol utama, tab aktif, FAB, centang
val BrandGreenDeep = Color(0xFF1F6817)   // akhir gradien header, dot status
val BrandGreenText = Color(0xFF2D6A14)   // teks hijau di atas mint
val BrandGreenInk = Color(0xFF1B5E12)    // ikon hijau pekat
val GaugeGreenLight = Color(0xFF67D23B)  // arc gauge (awal)
val GaugeGreen = Color(0xFF55B82C)       // arc gauge (akhir)

val HeaderGradient: Brush
    get() = Brush.verticalGradient(listOf(BrandGreen, BrandGreenDeep))

// Alias lama (dipertahankan agar kode lain tetap kompatibel)
val LimeAccent = GaugeGreenLight
val LimeGradientEnd = GaugeGreen
val AccentDeep = BrandGreenText

// Destructive
val DestructiveRed = Color(0xFFF04438)
val DestructiveWash = Color(0xFFFEE4E2)
val OnDestructiveWash = Color(0xFFB42318)

// Streak
val StreakOrange = Color(0xFFEA580C)

// 5 Kelompok Pangan (Isi Piringku)
// Pada desain: ikon berwarna per kelompok, latar mint (aktif) / netral, teks hijau.
val CarbAccent = Color(0xFFD97706)
val CarbBg = HighlightFill
val OnCarbBg = BrandGreenText

val AnimalAccent = Color(0xFFEA580C)
val AnimalBg = HighlightFill
val OnAnimalBg = BrandGreenText

val PlantAccent = Color(0xFF65A30D)
val PlantBg = HighlightFill
val OnPlantBg = BrandGreenText

val VeggieAccent = Color(0xFF059669)
val VeggieBg = HighlightFill
val OnVeggieBg = BrandGreenText

val FruitAccent = Color(0xFFDB2777)
val FruitBg = HighlightFill
val OnFruitBg = BrandGreenText
