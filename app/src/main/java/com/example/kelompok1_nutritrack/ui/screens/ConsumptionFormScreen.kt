package com.example.kelompok1_nutritrack.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kelompok1_nutritrack.R
import com.example.kelompok1_nutritrack.data.local.FoodRecordEntity
import com.example.kelompok1_nutritrack.data.model.FoodGroup
import com.example.kelompok1_nutritrack.data.model.MealTime
import com.example.kelompok1_nutritrack.data.model.NutritionReference
import com.example.kelompok1_nutritrack.data.model.PortionUnit
import com.example.kelompok1_nutritrack.domain.NutriTrackLogic
import com.example.kelompok1_nutritrack.ui.components.*
import com.example.kelompok1_nutritrack.ui.theme.*
import com.example.kelompok1_nutritrack.ui.viewmodel.NutriTrackViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConsumptionFormScreen(
    recordId: Long?,
    nutriTrackViewModel: NutriTrackViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var existingRecord by remember { mutableStateOf<FoodRecordEntity?>(null) }
    var showUrtGuideSheet by remember { mutableStateOf(false) }

    val todayDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }

    var selectedDate by remember { mutableStateOf(todayDate) }
    var selectedMealTime by remember { mutableStateOf(MealTime.SARAPAN) }
    var foodNameInput by remember { mutableStateOf("") }
    var selectedFoodGroup by remember { mutableStateOf(FoodGroup.PROTEIN_HEWANI) }
    var portionInput by remember { mutableStateOf("1.0") }
    var selectedPortionUnit by remember { mutableStateOf(PortionUnit.PORSI) }
    var notesInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val isEditMode = recordId != null && recordId > 0

    val formattedDateLabel = remember(selectedDate) {
        try {
            val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(selectedDate)
            if (parsed != null) {
                SimpleDateFormat("EEE, d MMM yyyy", Locale("id", "ID")).format(parsed)
            } else selectedDate
        } catch (_: Exception) {
            selectedDate
        }
    }

    LaunchedEffect(recordId) {
        if (isEditMode && recordId != null) {
            coroutineScope.launch {
                val record = nutriTrackViewModel.getRecordById(recordId)
                if (record != null) {
                    existingRecord = record
                    selectedDate = record.date
                    selectedMealTime = MealTime.entries.find { it.name == record.mealTime } ?: MealTime.SARAPAN
                    foodNameInput = record.foodName
                    selectedFoodGroup = FoodGroup.entries.find { it.name == record.foodGroup } ?: FoodGroup.PROTEIN_HEWANI
                    portionInput = NutriTrackLogic.formatPorsi(record.portion)
                    selectedPortionUnit = PortionUnit.entries.find { it.name == record.portionUnit } ?: PortionUnit.PORSI
                    notesInput = record.notes
                }
            }
        }
    }

    fun resetForm() {
        if (isEditMode && existingRecord != null) {
            selectedDate = existingRecord!!.date
            selectedMealTime = MealTime.entries.find { it.name == existingRecord!!.mealTime } ?: MealTime.SARAPAN
            foodNameInput = existingRecord!!.foodName
            selectedFoodGroup = FoodGroup.entries.find { it.name == existingRecord!!.foodGroup } ?: FoodGroup.PROTEIN_HEWANI
            portionInput = NutriTrackLogic.formatPorsi(existingRecord!!.portion)
            selectedPortionUnit = PortionUnit.entries.find { it.name == existingRecord!!.portionUnit } ?: PortionUnit.PORSI
            notesInput = existingRecord!!.notes
        } else {
            selectedDate = todayDate
            selectedMealTime = MealTime.SARAPAN
            foodNameInput = ""
            selectedFoodGroup = FoodGroup.PROTEIN_HEWANI
            portionInput = "1.0"
            selectedPortionUnit = PortionUnit.PORSI
            notesInput = ""
        }
        errorMessage = null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBg)
            .statusBarsPadding()
    ) {
        // ===== Top App Bar (Light Canvas + Floating Circle Buttons) =====
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleIconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = PrimaryInk,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = if (isEditMode) "Ubah Catatan Makan" else "Catat Makanan Baru",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp,
                color = PrimaryInk
            )

            CircleIconButton(onClick = { showUrtGuideSheet = true }) {
                Text("?", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = PrimaryInk)
            }
        }

        // ===== Form Content =====
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 32.dp)
        ) {
            // Hero Banner: Lengkapi Piringmu
            item {
                MintCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    alpha = 0.85f
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_plate_hero),
                            contentDescription = "Lengkapi Piringmu",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(80.dp)
                                .height(56.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(SurfaceWhite)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Lengkapi Piringmu",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryInk
                            )
                            Text(
                                text = "Pantau 5 kelompok pangan",
                                fontSize = 13.sp,
                                color = PrimaryInk.copy(alpha = 0.78f)
                            )
                        }
                    }
                }
            }

            // Waktu Makan Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle(text = "Waktu Makan")

                    // Date Pill
                    Row(
                        modifier = Modifier
                            .height(34.dp)
                            .softShadow(CircleShape, 4.dp, 0.06f)
                            .clip(CircleShape)
                            .background(SurfaceWhite)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_calendar_today),
                            contentDescription = "Tanggal",
                            tint = SecondaryText,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = formattedDateLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = PrimaryInk
                        )
                    }

                    // MealTime Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MealTime.entries.forEach { meal ->
                            NutriChip(
                                text = meal.label,
                                selected = selectedMealTime == meal,
                                onClick = { selectedMealTime = meal },
                                height = 34.dp
                            )
                        }
                    }
                }
            }

            // Nama Makanan Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle(text = "Nama Makanan", required = true)

                    OutlinedTextField(
                        value = foodNameInput,
                        onValueChange = {
                            foodNameInput = it
                            errorMessage = null
                        },
                        placeholder = {
                            Text(
                                "Pepes Ikan Kembung",
                                fontSize = 14.sp,
                                color = SecondaryText
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceWhite,
                            unfocusedContainerColor = SurfaceWhite,
                            focusedBorderColor = BrandGreen,
                            unfocusedBorderColor = SurfaceMuted,
                            cursorColor = BrandGreen,
                            focusedTextColor = PrimaryInk,
                            unfocusedTextColor = PrimaryInk
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    val quickAddList = NutritionReference.getQuickAddChips(selectedFoodGroup)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickAddList.forEach { chipText ->
                            Text(
                                text = "+ $chipText",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = BrandGreenText,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(HighlightFill.copy(alpha = 0.7f))
                                    .clickable {
                                        foodNameInput = chipText
                                        errorMessage = null
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Kelompok Pangan Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle(text = "Kelompok Pangan", required = true)

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FoodGroup.entries.forEach { group ->
                            val isSelected = selectedFoodGroup == group
                            val iconRes = NutritionReference.getCategoryDrawableRes(group)

                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) HighlightFill else HighlightFill.copy(alpha = 0.55f),
                                border = if (isSelected) BorderStroke(1.5.dp, BrandGreen.copy(alpha = 0.45f)) else null,
                                shadowElevation = if (isSelected) 2.dp else 0.dp,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { selectedFoodGroup = group }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(id = iconRes),
                                        contentDescription = group.label,
                                        tint = if (isSelected) BrandGreenInk else group.accentColor(),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = group.label,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (isSelected) BrandGreenInk else BrandGreenText
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = "Terpilih",
                                            tint = BrandGreenInk,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Takaran Porsi Stepper & URT Box
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle(text = "Takaran Porsi", required = true)
                    PortionStepperUrtBox(
                        portionText = portionInput,
                        onPortionChange = {
                            portionInput = it
                            errorMessage = null
                        },
                        foodGroup = selectedFoodGroup,
                        selectedUnit = selectedPortionUnit,
                        onUnitChange = { selectedPortionUnit = it }
                    )
                }
            }

            // Catatan (Opsional)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle(text = "Catatan (Opsional)")
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        placeholder = {
                            Text(
                                "Contoh: dikukus, tanpa santan...",
                                fontSize = 14.sp,
                                color = SecondaryText
                            )
                        },
                        minLines = 3,
                        maxLines = 4,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceWhite,
                            unfocusedContainerColor = SurfaceWhite,
                            focusedBorderColor = BrandGreen,
                            unfocusedBorderColor = SurfaceMuted,
                            cursorColor = BrandGreen,
                            focusedTextColor = PrimaryInk,
                            unfocusedTextColor = PrimaryInk
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (errorMessage != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DestructiveWash,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Error",
                                tint = DestructiveRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = errorMessage!!,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = OnDestructiveWash
                            )
                        }
                    }
                }
            }

            // Bottom Action Buttons: Reset (White Pill) & + Simpan Catatan (Green Pill)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(0.7f)
                            .height(48.dp)
                            .softShadow(CircleShape, 6.dp, 0.08f)
                            .clip(CircleShape)
                            .background(SurfaceWhite)
                            .clickable {
                                if (isEditMode) onNavigateBack() else resetForm()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isEditMode) "Batal" else "Reset",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = PrimaryInk
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .greenGlow(CircleShape, 10.dp)
                            .clip(CircleShape)
                            .background(BrandGreen)
                            .clickable {
                                val validationError = NutriTrackLogic.validateInput(
                                    foodName = foodNameInput,
                                    portionText = portionInput
                                )
                                if (validationError != null) {
                                    errorMessage = validationError
                                } else {
                                    val validPortion = portionInput.trim().replace(",", ".").toDouble()
                                    if (isEditMode && existingRecord != null) {
                                        val updatedEntity = existingRecord!!.copy(
                                            date = selectedDate,
                                            mealTime = selectedMealTime.name,
                                            foodName = foodNameInput.trim(),
                                            foodGroup = selectedFoodGroup.name,
                                            portion = validPortion,
                                            portionUnit = selectedPortionUnit.name,
                                            notes = notesInput.trim()
                                        )
                                        nutriTrackViewModel.updateRecord(updatedEntity)
                                        Toast.makeText(context, "Perubahan catatan berhasil disimpan", Toast.LENGTH_SHORT).show()
                                    } else {
                                        nutriTrackViewModel.insertRecord(
                                            foodName = foodNameInput.trim(),
                                            mealTime = selectedMealTime.name,
                                            foodGroup = selectedFoodGroup.name,
                                            portion = validPortion,
                                            portionUnit = selectedPortionUnit.name,
                                            notes = notesInput.trim(),
                                            date = selectedDate
                                        )
                                        Toast.makeText(context, "Catatan makanan berhasil disimpan", Toast.LENGTH_SHORT).show()
                                    }
                                    onNavigateBack()
                                }
                            },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Simpan",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEditMode) "Simpan Perubahan" else "Simpan Catatan",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }

    if (showUrtGuideSheet) {
        UrtGuideBottomSheet(onDismissRequest = { showUrtGuideSheet = false })
    }
}
