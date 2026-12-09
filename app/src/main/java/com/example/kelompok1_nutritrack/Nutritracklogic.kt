package com.example.kelompok1_nutritrack

import kotlin.math.roundToInt

data class NutriSummary(
    val totalRecords: Int,
    val distinctGroupsCount: Int,
    val totalGrams: Double,
    val diversityStatus: String,
    val educationalMessage: String,
    val isDiverse: Boolean,
)

// Rekap per kelompok pangan: muncul di berapa catatan & berapa gram
data class GroupStat(
    val group: FoodGroup,
    val count: Int,
    val grams: Double,
    val share: Float,   // proporsi berat terhadap total (0f..1f)
)

object NutriTrackLogic {

    /** Besar langkah tombol − / + */
    const val STEP_GRAMS = 50.0
    const val MIN_STEP_GRAMS = 50.0
    const val MAX_GRAMS = 1000.0

    /** Berat awal saat sebuah kelompok dipilih (mendekati 1 porsi Pedoman Gizi Seimbang). */
    fun defaultGrams(group: FoodGroup): Double = when (group) {
        FoodGroup.KARBOHIDRAT -> 100.0     // ±1 centong nasi
        FoodGroup.PROTEIN_HEWANI -> 50.0   // ±1 potong sedang ayam/ikan atau 1 butir telur
        FoodGroup.PROTEIN_NABATI -> 50.0   // ±2 potong sedang tempe
        FoodGroup.SAYURAN -> 100.0         // ±1 mangkuk kecil sayur matang
        FoodGroup.BUAH -> 100.0            // ±1 potong pepaya / 2 pisang ambon kecil
    }

    /** Angka gram untuk kotak input, contoh "150" atau "152.5". */
    fun gramInputText(value: Double): String {
        val tenths = (value * 10).roundToInt()
        return if (tenths % 10 == 0) (tenths / 10).toString() else (tenths / 10.0).toString()
    }

    /** Teks gram untuk tampilan, contoh "250 g" atau "1.250 g" (pemisah ribuan titik). */
    fun formatGram(value: Double): String {
        val n = value.roundToInt()
        val text = if (n >= 1000) {
            "${n / 1000}.${(n % 1000).toString().padStart(3, '0')}"
        } else {
            n.toString()
        }
        return "$text g"
    }

    /** Mengubah teks berat ("150" / "152,5") menjadi angka, null jika bukan angka. */
    fun parseGrams(text: String): Double? =
        text.trim().replace(",", ".").toDoubleOrNull()

    /** Validasi berat satu kelompok. Mengembalikan pesan error atau null jika valid. */
    fun validateGrams(group: FoodGroup, gramsText: String): String? {
        if (gramsText.trim().isEmpty()) {
            return "Berat ${group.label} wajib diisi."
        }
        val grams = parseGrams(gramsText)
            ?: return "Berat ${group.label} harus berupa angka yang valid (contoh: 100 atau 150)."

        if (grams <= 0.0) {
            return "Berat ${group.label} harus lebih besar dari 0 gram."
        }
        if (grams > MAX_GRAMS) {
            return "Berat ${group.label} tidak wajar (maksimal ${MAX_GRAMS.roundToInt()} gram)."
        }
        return null
    }

    /**
     * Validasi seluruh form.
     * @param grams kelompok yang dipilih beserta teks beratnya (gram)
     */
    fun validateInput(foodName: String, grams: Map<FoodGroup, String>): String? {
        if (foodName.trim().isEmpty()) {
            return "Nama makanan tidak boleh kosong."
        }
        if (grams.isEmpty()) {
            return "Pilih minimal 1 kelompok makanan."
        }
        // Urutkan sesuai urutan enum agar pesan error konsisten
        FoodGroup.entries.filter { it in grams }.forEach { group ->
            val error = validateGrams(group, grams.getValue(group))
            if (error != null) return error
        }
        return null
    }

    /** Hasil tombol −: turun 50 g, tidak kurang dari 50 g. */
    fun decreaseGrams(text: String, group: FoodGroup): Double {
        val current = parseGrams(text) ?: defaultGrams(group)
        return (current - STEP_GRAMS).coerceAtLeast(MIN_STEP_GRAMS)
    }

    /** Hasil tombol +: naik 50 g, tidak lebih dari 1000 g. */
    fun increaseGrams(text: String, group: FoodGroup): Double {
        val current = parseGrams(text) ?: (defaultGrams(group) - STEP_GRAMS)
        return (current + STEP_GRAMS).coerceAtMost(MAX_GRAMS)
    }

    fun calculateSummary(records: List<FoodRecord>): NutriSummary {
        val allComponents = records.flatMap { it.components }
        val totalRecords = records.size
        val distinctGroupsCount = allComponents.map { it.group }.distinct().size
        val totalGrams = allComponents.sumOf { it.grams }

        val isDiverse = distinctGroupsCount >= 3
        val diversityStatus = if (isDiverse) "Cukup Bervariasi" else "Belum Bervariasi"

        val educationalMessage = when {
            totalRecords == 0 -> "Coba tambahkan variasi sayuran hijau, lauk protein, atau buah segar untuk melengkapi piring gizi seimbang hari ini!"
            !isDiverse -> "Baru mencakup $distinctGroupsCount dari 5 jenis pangan. Coba tambahkan variasi sayuran hijau atau buah segar untuk melengkapi piring gizi seimbang hari ini!"
            else -> "Hebat! Konsumsi harianmu sudah mencakup $distinctGroupsCount jenis kelompok pangan yang berbeda."
        }

        return NutriSummary(
            totalRecords = totalRecords,
            distinctGroupsCount = distinctGroupsCount,
            totalGrams = totalGrams,
            diversityStatus = diversityStatus,
            educationalMessage = educationalMessage,
            isDiverse = isDiverse,
        )
    }

    fun groupBreakdown(records: List<FoodRecord>): List<GroupStat> {
        val allComponents = records.flatMap { it.components }
        val totalGrams = allComponents.sumOf { it.grams }
        return FoodGroup.entries.map { group ->
            val grams = allComponents.filter { it.group == group }.sumOf { it.grams }
            GroupStat(
                group = group,
                count = records.count { record -> record.components.any { it.group == group } },
                grams = grams,
                share = if (totalGrams > 0.0) (grams / totalGrams).toFloat() else 0f,
            )
        }
    }
}
