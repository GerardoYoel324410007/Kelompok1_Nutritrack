package com.example.kelompok1_nutritrack.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelompok1_nutritrack.data.local.FoodRecordEntity
import com.example.kelompok1_nutritrack.data.local.NutriTrackDatabase
import com.example.kelompok1_nutritrack.data.repository.FoodRepository
import com.example.kelompok1_nutritrack.domain.DashboardMetrics
import com.example.kelompok1_nutritrack.domain.NutriTrackLogic
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class NutriTrackViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FoodRepository

    private val _currentUserId = MutableStateFlow("guest")
    val currentUserId: StateFlow<String> = _currentUserId.asStateFlow()

    private val todayDateString: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    private val _selectedDate = MutableStateFlow(todayDateString)
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedMealTimeFilter = MutableStateFlow<String?>(null)
    val selectedMealTimeFilter: StateFlow<String?> = _selectedMealTimeFilter.asStateFlow()

    private val _selectedFoodGroupFilter = MutableStateFlow<String?>(null)
    val selectedFoodGroupFilter: StateFlow<String?> = _selectedFoodGroupFilter.asStateFlow()

    init {
        val activeDao = NutriTrackDatabase.getActiveDao(application)
        repository = FoodRepository(activeDao)
    }

    fun setUserId(userId: String) {
        _currentUserId.value = userId.ifEmpty { "guest" }
    }

    val userFoodRecords: StateFlow<List<FoodRecordEntity>> = _currentUserId
        .flatMapLatest { uid -> repository.getAllRecordsByUser(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredFoodRecords: StateFlow<List<FoodRecordEntity>> = combine(
        userFoodRecords,
        _searchQuery,
        _selectedDate,
        _selectedMealTimeFilter,
        _selectedFoodGroupFilter
    ) { records, query, date, mealFilter, groupFilter ->
        records.filter { record ->
            val matchesQuery = query.isEmpty() || record.foodName.contains(query, ignoreCase = true)
            val matchesDate = date.isEmpty() || record.date == date
            val matchesMeal = mealFilter == null || record.mealTime == mealFilter
            val matchesGroup = groupFilter == null || record.foodGroup == groupFilter
            matchesQuery && matchesDate && matchesMeal && matchesGroup
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardMetrics: StateFlow<DashboardMetrics> = userFoodRecords.map { records ->
        val todayRecords = records.filter { it.date == todayDateString }
        NutriTrackLogic.calculateDashboardMetrics(todayRecords)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardMetrics())

    fun onDateSelected(date: String) {
        _selectedDate.value = date
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onMealTimeFilterChanged(mealTime: String?) {
        _selectedMealTimeFilter.value = mealTime
    }

    fun onFoodGroupFilterChanged(foodGroup: String?) {
        _selectedFoodGroupFilter.value = foodGroup
    }

    fun resetFilters() {
        _searchQuery.value = ""
        _selectedMealTimeFilter.value = null
        _selectedFoodGroupFilter.value = null
        _selectedDate.value = todayDateString
    }

    fun insertRecord(
        foodName: String,
        mealTime: String,
        foodGroup: String,
        portion: Double,
        portionUnit: String = "PORSI",
        notes: String,
        date: String = todayDateString
    ) {
        viewModelScope.launch {
            val entity = FoodRecordEntity(
                userId = _currentUserId.value,
                date = date,
                mealTime = mealTime,
                foodName = foodName,
                foodGroup = foodGroup,
                portion = portion,
                portionUnit = portionUnit,
                notes = notes
            )
            repository.insertRecord(entity)
        }
    }

    fun updateRecord(entity: FoodRecordEntity) {
        viewModelScope.launch {
            repository.updateRecord(entity)
        }
    }

    fun deleteRecord(entity: FoodRecordEntity) {
        viewModelScope.launch {
            repository.deleteRecord(entity)
        }
    }

    suspend fun getRecordById(id: Long): FoodRecordEntity? {
        return repository.getRecordById(id, _currentUserId.value)
    }
}
