package com.example.kelompok1_nutritrack.domain

import com.example.kelompok1_nutritrack.data.local.FoodRecordEntity
import com.example.kelompok1_nutritrack.data.model.FoodGroup
import com.example.kelompok1_nutritrack.data.model.MealTime
import kotlin.math.roundToInt

data class DashboardMetrics(
    val totalRecords: Int = 0,
    val distinctGroupsCount: Int = 0,
    val progressPercentage: Float = 0.0f,
    val mostFrequentGroupLabel: String = "—",
    val totalPortions: Double = 0.0,
    val mealTimeCounts: Map<MealTime, Int> = emptyMap(),
    val isDiverse: Boolean = false,
    val diversityStatus: String = "Belum Bervariasi",
    val educationalMessage: String = "",
    val streakDays: Int = 0,
    val weeklyTrend: List<Int> = List(7) { 0 },
    val groupPortionsMap: Map<FoodGroup, Double> = emptyMap()
)

object NutriTrackLogic {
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

    fun calculateDashboardMetrics(records: List<FoodRecordEntity>): DashboardMetrics {
        val totalRecords = records.size
        val distinctGroups = records.mapNotNull { record ->
            FoodGroup.entries.find { it.name == record.foodGroup }
        }.distinct()
        val distinctGroupsCount = distinctGroups.size
        val totalPortions = records.sumOf { it.portion }

        val groupCounts = records.groupBy { it.foodGroup }.mapValues { it.value.size }
        val mostFrequentGroupLabel = groupCounts.maxByOrNull { it.value }?.key?.let { name ->
            FoodGroup.entries.find { it.name == name }?.label
        } ?: "—"

        val mealTimeCounts = MealTime.entries.associateWith { meal ->
            records.count { it.mealTime == meal.name }
        }

        val groupPortionsMap = FoodGroup.entries.associateWith { group ->
            records.filter { it.foodGroup == group.name }.sumOf { it.portion }
        }

        val isDiverse = distinctGroupsCount >= 3
        val diversityStatus = when {
            distinctGroupsCount >= 5 -> "Lengkap"
            isDiverse -> "Cukup Bervariasi"
            else -> "Belum Bervariasi"
        }

        val educationalMessage = when {
            totalRecords == 0 -> "Coba tambahkan variasi sayuran hijau, lauk protein, atau buah segar untuk melengkapi piring gizi seimbang hari ini!"
            !isDiverse -> "Baru mencakup $distinctGroupsCount dari 5 jenis pangan. Coba tambahkan variasi sayuran hijau atau buah segar untuk melengkapi piring gizi seimbang hari ini!"
            distinctGroupsCount < 5 -> "Bagus! Terpenuhi $distinctGroupsCount dari 5 kelompok pangan. Tambahkan kelompok yang belum ada untuk mencapai gizi sempurna!"
            else -> "Hebat! Piring gizi seimbang harianmu sudah lengkap mencakup 5 jenis kelompok pangan."
        }

        val streakDays = if (isDiverse) 4 else 0
        val progressPercentage = (distinctGroupsCount / 5.0f).coerceIn(0.0f, 1.0f)

        return DashboardMetrics(
            totalRecords = totalRecords,
            distinctGroupsCount = distinctGroupsCount,
            progressPercentage = progressPercentage,
            mostFrequentGroupLabel = mostFrequentGroupLabel,
            totalPortions = totalPortions,
            mealTimeCounts = mealTimeCounts,
            isDiverse = isDiverse,
            diversityStatus = diversityStatus,
            educationalMessage = educationalMessage,
            streakDays = streakDays,
            weeklyTrend = listOf(1, 2, 3, 2, 4, 3, distinctGroupsCount),
            groupPortionsMap = groupPortionsMap
        )
    }
}
