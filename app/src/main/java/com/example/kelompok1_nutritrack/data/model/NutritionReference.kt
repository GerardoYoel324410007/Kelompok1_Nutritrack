package com.example.kelompok1_nutritrack.data.model

import com.example.kelompok1_nutritrack.R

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

object NutritionReference {
    fun getUrtReference(group: FoodGroup, portion: Double, unit: PortionUnit = PortionUnit.PORSI): String {
        val porsiFormatted = if (portion % 1.0 == 0.0) portion.toInt().toString() else portion.toString()
        val unitText = "${unit.shortLabel}"
        return when (group) {
            FoodGroup.KARBOHIDRAT ->
                "1 Porsi ≈ ±100g nasi (¾ gelas / ~2 centong). Saat ini: $porsiFormatted $unitText"
            FoodGroup.PROTEIN_HEWANI ->
                "1 Porsi ≈ 1 potong sedang ikan/daging (40g) / 1 telur (50g). Saat ini: $porsiFormatted $unitText"
            FoodGroup.PROTEIN_NABATI ->
                "1 Porsi ≈ 2 potong sedang tempe (50g) / 1 potong besar tahu (100g). Saat ini: $porsiFormatted $unitText"
            FoodGroup.SAYURAN ->
                "1 Porsi ≈ 1 mangkok sedang / 1 gelas sayur matang (±100g). Saat ini: $porsiFormatted $unitText"
            FoodGroup.BUAH ->
                "1 Porsi ≈ 1 buah pisang/apel sedang atau 1 potong pepaya (±100-150g). Saat ini: $porsiFormatted $unitText"
        }
    }

    fun getQuickAddChips(group: FoodGroup): List<String> = when (group) {
        FoodGroup.KARBOHIDRAT -> listOf("Nasi Merah", "Nasi Putih", "Kentang Rebus", "Roti Gandum", "Ubi Kukus")
        FoodGroup.PROTEIN_HEWANI -> listOf("Pepes Ikan Kembung", "Dada Ayam Panggang", "Telur Rebus", "Daging Sapi Tumis")
        FoodGroup.PROTEIN_NABATI -> listOf("Tempe Goreng Bumbu", "Tahu Kukus", "Tumis Tahu Tempe", "Edamame Rebus")
        FoodGroup.SAYURAN -> listOf("Tumis Kangkung", "Sup Bayam", "Capcay Sayur", "Salad Sayur", "Brokoli Kukus")
        FoodGroup.BUAH -> listOf("Pisang Ambon", "Pepaya Potong", "Apel Merah", "Alpukat", "Jeruk Manis")
    }

    fun getCategoryDrawableRes(group: FoodGroup): Int = when (group) {
        FoodGroup.KARBOHIDRAT -> R.drawable.ic_food_karbo
        FoodGroup.PROTEIN_HEWANI -> R.drawable.ic_food_hewani
        FoodGroup.PROTEIN_NABATI -> R.drawable.ic_food_nabati
        FoodGroup.SAYURAN -> R.drawable.ic_food_sayur
        FoodGroup.BUAH -> R.drawable.ic_food_buah
    }

    fun get2DCategoryDrawableRes(group: FoodGroup): Int = when (group) {
        FoodGroup.KARBOHIDRAT -> R.drawable.cat_karbohidrat
        FoodGroup.PROTEIN_HEWANI -> R.drawable.cat_protein_hewani
        FoodGroup.PROTEIN_NABATI -> R.drawable.cat_protein_nabati
        FoodGroup.SAYURAN -> R.drawable.cat_sayuran
        FoodGroup.BUAH -> R.drawable.cat_buah
    }

    fun getMealTimeDrawableRes(meal: MealTime): Int = when (meal) {
        MealTime.SARAPAN -> R.drawable.ic_meal_sarapan
        MealTime.MAKAN_SIANG -> R.drawable.ic_meal_siang
        MealTime.MAKAN_MALAM -> R.drawable.ic_meal_malam
        MealTime.CAMILAN -> R.drawable.ic_meal_camilan
    }
}

