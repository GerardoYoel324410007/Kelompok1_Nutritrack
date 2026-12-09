@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.kelompok1_nutritrack

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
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
    // Kelompok yang dipilih beserta teks beratnya dalam gram (bisa lebih dari satu)
    val selectedGrams = remember {
        mutableStateMapOf(
            FoodGroup.KARBOHIDRAT to NutriTrackLogic.gramInputText(NutriTrackLogic.defaultGrams(FoodGroup.KARBOHIDRAT)),
        )
    }
    var notesInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val summary = NutriTrackLogic.calculateSummary(foodRecords)
    val consumedGroups = foodRecords.flatMap { record -> record.components.map { it.group } }.toSet()
    val groupStats = NutriTrackLogic.groupBreakdown(foodRecords)

    fun resetForm() {
        selectedMealTime = MealTime.SARAPAN
        foodNameInput = ""
        selectedGrams.clear()
        selectedGrams[FoodGroup.KARBOHIDRAT] =
            NutriTrackLogic.gramInputText(NutriTrackLogic.defaultGrams(FoodGroup.KARBOHIDRAT))
        notesInput = ""
        errorMessage = null
    }

    fun submitForm() {
        val validationError = NutriTrackLogic.validateInput(
            foodName = foodNameInput,
            grams = selectedGrams.toMap(),
        )
        if (validationError != null) {
            errorMessage = validationError
        } else {
            val components = FoodGroup.entries
                .filter { it in selectedGrams }
                .map { group ->
                    FoodComponent(
                        group = group,
                        grams = NutriTrackLogic.parseGrams(selectedGrams.getValue(group)) ?: 0.0,
                    )
                }
            val newRecord = FoodRecord(
                mealTime = selectedMealTime,
                foodName = foodNameInput.trim(),
                components = components,
                notes = notesInput.trim(),
            )
            foodRecords.add(0, newRecord)
            resetForm()
        }
    }

    Scaffold(
        containerColor = StitchColors.Background,
        topBar = {
            // 1. Top App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StitchColors.Background)
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    IconTile(
                        icon = Icons.Outlined.Eco,
                        background = StitchColors.Primary,
                        tint = StitchColors.OnPrimary,
                        size = 42,
                        iconSize = 22,
                    )
                    Column {
                        Text(
                            text = "NutriTrack",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = StitchColors.TextPrimary,
                        )
                        Text(
                            text = "Edukasi Gizi Seimbang & Keragaman Pangan",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = StitchColors.TextSecondary,
                        )
                    }
                }
                Surface(
                    onClick = { /* Menu opsional */ },
                    shape = RoundedCornerShape(12.dp),
                    color = StitchColors.Surface,
                    border = BorderStroke(1.dp, StitchColors.Border),
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu Lainnya",
                            tint = StitchColors.TextPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 32.dp),
        ) {
            // 2. Kartu Ringkasan Gizi Harian (hero hijau)
            item {
                StitchSummaryCard(summary = summary, consumedGroups = consumedGroups)
            }

            // 2b. Rincian per kelompok pangan (bar per kelompok)
            item {
                GroupBreakdownCard(stats = groupStats)
            }

            // 3. Disclaimer edukatif
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Info",
                        tint = StitchColors.Primary,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(top = 1.dp),
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = StitchColors.TextPrimary)) {
                                append("Catatan: ")
                            }
                            append("Indikator hanya bersifat edukatif dan refleksi diri, bukan penilaian klinis atau diagnosis status gizi.")
                        },
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = StitchColors.TextSecondary,
                    )
                }
            }

            // 4. Form Input Makanan
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = StitchColors.Surface,
                    border = BorderStroke(1.dp, StitchColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        // Header Form
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            IconTile(
                                icon = Icons.Outlined.Edit,
                                background = StitchColors.PrimarySoft,
                                tint = StitchColors.Primary,
                            )
                            Column {
                                Text(
                                    text = "Tambah Catatan Makanan",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StitchColors.TextPrimary,
                                )
                                Text(
                                    text = "Kolom bertanda * wajib diisi",
                                    fontSize = 12.sp,
                                    color = StitchColors.TextSecondary,
                                )
                            }
                        }

                        // Input 1: Waktu Makan
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            RequiredFieldLabel("Waktu Makan")
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MealTime.entries.forEach { meal ->
                                    MealTimeOption(
                                        meal = meal,
                                        selected = selectedMealTime == meal,
                                        onClick = { selectedMealTime = meal },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }

                        // Input 2: Nama Makanan
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            RequiredFieldLabel("Nama Makanan / Menu")
                            NutriTextField(
                                value = foodNameInput,
                                onValueChange = {
                                    foodNameInput = it
                                    errorMessage = null
                                },
                                placeholder = "Contoh: Nasi Pecel, Soto Ayam, Pisang",
                                leadingIcon = Icons.Outlined.Restaurant,
                                isError = errorMessage != null && foodNameInput.isBlank(),
                            )
                        }

                        // Input 3: Kelompok Makanan (boleh lebih dari satu)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                RequiredFieldLabel("Kelompok Makanan")
                                HelperText("Boleh pilih lebih dari satu untuk makanan campuran")
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FoodGroup.entries.forEach { group ->
                                    FoodGroupChip(
                                        group = group,
                                        selected = group in selectedGrams,
                                        onClick = {
                                            if (group in selectedGrams) {
                                                selectedGrams.remove(group)
                                            } else {
                                                selectedGrams[group] =
                                                    NutriTrackLogic.gramInputText(NutriTrackLogic.defaultGrams(group))
                                            }
                                            errorMessage = null
                                        },
                                    )
                                }
                            }
                        }

                        // Input 4: Berat per Kelompok dalam gram (Stepper ±50 g + TextField untuk Uji Validasi)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                RequiredFieldLabel("Berat per Kelompok (gram)")
                                HelperText("Ketik angka atau tekan − / + (±50 g sekali tekan, maks. 1000 g)")
                            }
                            val chosenGroups = FoodGroup.entries.filter { it in selectedGrams }
                            if (chosenGroups.isEmpty()) {
                                EmptyGramHint()
                            } else {
                                chosenGroups.forEach { group ->
                                    val text = selectedGrams[group] ?: ""
                                    GramRow(
                                        group = group,
                                        value = text,
                                        isError = errorMessage != null &&
                                            NutriTrackLogic.validateGrams(group, text) != null,
                                        onValueChange = {
                                            selectedGrams[group] = it
                                            errorMessage = null
                                        },
                                        onDecrease = {
                                            selectedGrams[group] = NutriTrackLogic.gramInputText(
                                                NutriTrackLogic.decreaseGrams(text, group),
                                            )
                                            errorMessage = null
                                        },
                                        onIncrease = {
                                            selectedGrams[group] = NutriTrackLogic.gramInputText(
                                                NutriTrackLogic.increaseGrams(text, group),
                                            )
                                            errorMessage = null
                                        },
                                    )
                                }
                                val formTotal = chosenGroups.sumOf {
                                    NutriTrackLogic.parseGrams(selectedGrams[it] ?: "") ?: 0.0
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "${chosenGroups.size} kelompok dipilih",
                                        fontSize = 13.sp,
                                        color = StitchColors.TextSecondary,
                                    )
                                    Text(
                                        text = "Total ${NutriTrackLogic.formatGram(formTotal)}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = StitchColors.TextPrimary,
                                    )
                                }
                            }
                        }

                        // Input 5: Catatan Opsional
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            RequiredFieldLabel("Catatan", required = false)
                            NutriTextField(
                                value = notesInput,
                                onValueChange = { notesInput = it },
                                placeholder = "Contoh: Tanpa santan / dikukus",
                                leadingIcon = Icons.Outlined.Description,
                            )
                        }

                        // Kotak Pesan Validasi Error
                        val currentError = errorMessage
                        if (currentError != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(StitchColors.ErrorSoft)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ErrorOutline,
                                    contentDescription = "Error",
                                    tint = StitchColors.Error,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = currentError,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = StitchColors.OnErrorSoft,
                                )
                            }
                        }

                        // Tombol Aksi: RESET & TAMBAH
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = { resetForm() },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, StitchColors.BorderStrong),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = StitchColors.TextTertiary,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("RESET", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            }

                            Button(
                                onClick = { submitForm() },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StitchColors.Primary,
                                    contentColor = StitchColors.OnPrimary,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(52.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("TAMBAH", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            // 5. Header Riwayat Makan Hari Ini
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, end = 4.dp, top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Riwayat Makan Hari Ini",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StitchColors.TextPrimary,
                    )
                    val hasData = foodRecords.isNotEmpty()
                    Text(
                        text = "${foodRecords.size} catatan",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (hasData) StitchColors.Primary else StitchColors.TextSecondary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (hasData) StitchColors.PrimarySoft else StitchColors.NeutralChip)
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                }
            }

            // 6. Empty State atau Daftar Riwayat
            if (foodRecords.isEmpty()) {
                item {
                    StitchEmptyStateCard()
                }
            } else {
                items(foodRecords, key = { it.id }) { record ->
                    StitchHistoryItemCard(record = record) {
                        foodRecords.remove(record)
                    }
                }
            }
        }
    }
}

// =====================================================================
// KOMPONEN FORM (khusus layar ini)
// =====================================================================

@Composable
private fun nutriFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = StitchColors.Primary,
    unfocusedBorderColor = StitchColors.BorderStrong,
    errorBorderColor = StitchColors.Error,
    focusedContainerColor = StitchColors.Surface,
    unfocusedContainerColor = StitchColors.SurfaceMuted,
    errorContainerColor = StitchColors.Surface,
    focusedLeadingIconColor = StitchColors.Primary,
    unfocusedLeadingIconColor = StitchColors.TextSecondary,
    cursorColor = StitchColors.Primary,
    focusedTextColor = StitchColors.TextPrimary,
    unfocusedTextColor = StitchColors.TextPrimary,
)

@Composable
private fun NutriTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    isError: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(placeholder, fontSize = 14.sp, color = StitchColors.TextSecondary.copy(alpha = 0.7f))
        },
        leadingIcon = {
            Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(20.dp))
        },
        isError = isError,
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
        shape = RoundedCornerShape(14.dp),
        colors = nutriFieldColors(),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun HelperText(text: String) {
    Text(text = text, fontSize = 11.sp, lineHeight = 15.sp, color = StitchColors.TextSecondary)
}

@Composable
private fun EmptyGramHint() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(StitchColors.SurfaceMuted)
            .padding(14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Pilih kelompok makanan di atas untuk mengisi beratnya",
            fontSize = 12.sp,
            color = StitchColors.TextSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

/** Satu baris berat untuk satu kelompok: [emoji] Nama  [−] [ 100 ] g [+] */
@Composable
private fun GramRow(
    group: FoodGroup,
    value: String,
    isError: Boolean,
    onValueChange: (String) -> Unit,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    val style = group.style()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(style.softColor.copy(alpha = 0.55f))
            .padding(start = 10.dp, end = 8.dp, top = 8.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(style.softColor),
                contentAlignment = Alignment.Center,
            ) {
                Text(style.emoji, fontSize = 16.sp)
            }
            Text(
                text = group.label,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = style.textColor,
                modifier = Modifier.weight(1f),
            )
            StepperButton(
                icon = Icons.Default.Remove,
                contentDescription = "Kurangi 50 gram ${group.label}",
                onClick = onDecrease,
            )
            BasicGramField(value = value, isError = isError, onValueChange = onValueChange)
            StepperButton(
                icon = Icons.Default.Add,
                contentDescription = "Tambah 50 gram ${group.label}",
                onClick = onIncrease,
            )
        }
        // Patokan berat agar pengguna mudah memperkirakan gram tanpa timbangan
        Row(
            modifier = Modifier.padding(start = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = style.textColor.copy(alpha = 0.7f),
                modifier = Modifier
                    .size(13.dp)
                    .padding(top = 1.dp),
            )
            Text(
                text = style.gramGuide,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = StitchColors.TextSecondary,
            )
        }
    }
}

/** Kotak angka gram yang ringkas, dengan satuan "g" di dalamnya. */
@Composable
private fun BasicGramField(value: String, isError: Boolean, onValueChange: (String) -> Unit) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = StitchColors.TextPrimary,
        ),
        cursorBrush = SolidColor(StitchColors.Primary),
        modifier = Modifier
            .width(68.dp)
            .height(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isError) StitchColors.ErrorSoft else StitchColors.Surface)
            .border(
                width = if (isError) 2.dp else 1.dp,
                color = if (isError) StitchColors.Error else StitchColors.BorderStrong,
                shape = RoundedCornerShape(12.dp),
            ),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 6.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    innerTextField()
                }
                Text("g", fontSize = 12.sp, color = StitchColors.TextSecondary)
            }
        },
    )
}

@Composable
private fun StepperButton(icon: ImageVector, contentDescription: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = StitchColors.Surface,
        border = BorderStroke(1.dp, StitchColors.BorderStrong),
        modifier = Modifier.size(36.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = StitchColors.Primary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
