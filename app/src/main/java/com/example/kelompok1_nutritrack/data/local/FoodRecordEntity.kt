package com.example.kelompok1_nutritrack.data.local

data class FoodRecordEntity(
    val id: Long = 0,
    val userId: String,
    val date: String,
    val mealTime: String,
    val foodName: String,
    val foodGroup: String,
    val portion: Double,
    val portionUnit: String = "PORSI",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
