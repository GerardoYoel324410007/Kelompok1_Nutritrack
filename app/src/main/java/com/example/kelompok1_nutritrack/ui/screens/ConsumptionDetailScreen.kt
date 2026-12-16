package com.example.kelompok1_nutritrack.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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

@Composable
fun ConsumptionDetailScreen(
    recordId: Long,
    nutriTrackViewModel: NutriTrackViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var record by remember { mutableStateOf<FoodRecordEntity?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val metrics by nutriTrackViewModel.dashboardMetrics.collectAsState()

    LaunchedEffect(recordId) {
        coroutineScope.launch {
            record = nutriTrackViewModel.getRecordById(recordId)
        }
    }

    if (record == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CanvasBg),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = BrandGreen)
        }
        return
    }

    val currentRecord = record!!
    val foodGroupObj = FoodGroup.entries.find { it.name == currentRecord.foodGroup } ?: FoodGroup.KARBOHIDRAT
    val mealTimeLabel = MealTime.entries.find { it.name == currentRecord.mealTime }?.label ?: currentRecord.mealTime
    val portionUnitObj = PortionUnit.entries.find { it.name == currentRecord.portionUnit } ?: PortionUnit.PORSI
    val urtGuideText = NutritionReference.getUrtReference(foodGroupObj, currentRecord.portion, portionUnitObj)

    val formattedDate = remember(currentRecord.date) {
        try {
            val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(currentRecord.date)
            if (parsed != null) SimpleDateFormat("d MMM yyyy", Locale("id", "ID")).format(parsed) else currentRecord.date
        } catch (_: Exception) {
            currentRecord.date
        }
    }
    val formattedTime = remember(currentRecord.createdAt) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(currentRecord.createdAt)) + " WIB"
    }

    val loggedGroups = remember(metrics, foodGroupObj) {
        val fromMetrics = FoodGroup.entries.filter { (metrics.groupPortionsMap[it] ?: 0.0) > 0.0 }
        if (foodGroupObj in fromMetrics) fromMetrics else fromMetrics + foodGroupObj
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 36.dp)
        ) {
            // ===== Header Gradien + Hero Card Overlap Dinamis =====
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    GradientHeader {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 44.dp),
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
                                text = "Detail Konsumsi",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircleIconButton(onClick = { onNavigateToEdit(recordId) }) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Ubah",
                                        tint = PrimaryInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                CircleIconButton(
                                    onClick = { showDeleteDialog = true },
                                    containerColor = DestructiveWash
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Hapus",
                                        tint = OnDestructiveWash,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Hero Card overlapping header secara dinamis
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .overlapTop(26.dp)
                            .padding(horizontal = 20.dp)
                    ) {
                        NutriCard(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = 14.dp,
                            shadowAlpha = 0.08f
                        ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp, horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(CircleShape)
                                    .background(HighlightFill.copy(alpha = 0.85f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = NutritionReference.get2DCategoryDrawableRes(foodGroupObj)),
                                    contentDescription = foodGroupObj.label,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(60.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = currentRecord.foodName,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.3).sp,
                                color = PrimaryInk,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "${NutriTrackLogic.formatPorsi(currentRecord.portion)} ${portionUnitObj.label} • $mealTimeLabel",
                                fontSize = 14.sp,
                                color = SecondaryText
                            )
                        }
                    }
                    }
                }
            }

            // ===== Body Content =====
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // URT Gradient Info Card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(HighlightFill, HighlightFill.copy(alpha = 0.45f))
                                )
                            )
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(HighlightFill),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = NutritionReference.getCategoryDrawableRes(foodGroupObj)),
                                contentDescription = foodGroupObj.label,
                                tint = BrandGreenInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${foodGroupObj.label} • URT",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryInk
                            )
                            Text(
                                text = urtGuideText,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = PrimaryInk.copy(alpha = 0.85f)
                            )
                        }
                    }

                    // 2x2 Mint Metric Grid
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DetailMetricTile(
                                label = "Tanggal",
                                value = formattedDate,
                                alpha = 0.4f,
                                modifier = Modifier.weight(1f)
                            )
                            DetailMetricTile(
                                label = "Waktu",
                                value = mealTimeLabel,
                                alpha = 0.4f,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DetailMetricTile(
                                label = "Porsi",
                                value = "${NutriTrackLogic.formatPorsi(currentRecord.portion)} ${portionUnitObj.shortLabel}",
                                alpha = 0.4f,
                                modifier = Modifier.weight(1f)
                            )
                            DetailMetricTile(
                                label = "Jam",
                                value = formattedTime,
                                alpha = 0.85f,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Catatan Pengguna
                    if (currentRecord.notes.isNotEmpty()) {
                        NutriCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            elevation = 6.dp,
                            shadowAlpha = 0.05f
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(HighlightFill),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_edit_note),
                                        contentDescription = "Catatan",
                                        tint = BrandGreenInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = "\"${currentRecord.notes}\"",
                                    fontSize = 14.sp,
                                    color = SecondaryText
                                )
                            }
                        }
                    }

                    // 5 Kelompok Pangan
                    NutriCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevation = 6.dp,
                        shadowAlpha = 0.05f
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "5 Kelompok Pangan",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PrimaryInk
                                )
                                StatusPill(
                                    text = "${loggedGroups.size} / 5",
                                    showDot = false
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                FoodGroup.entries.forEach { group ->
                                    FoodGroupBadge(
                                        group = group,
                                        active = group in loggedGroups,
                                        size = 42.dp
                                    )
                                }
                            }
                        }
                    }

                    // Edukasi Isi Piringku
                    NutriCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevation = 6.dp,
                        shadowAlpha = 0.05f
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(HighlightFill),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.edu_isi_piringku),
                                    contentDescription = "Isi Piringku",
                                    modifier = Modifier.size(44.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StatusPill(
                                    text = "Isi Piringku",
                                    showDot = false,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "Anjuran: 2–4 porsi lauk/hari bersama sayur & buah.",
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    color = SecondaryText
                                )
                            }
                        }
                    }

                    // Pelengkap Hari Ini
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Pelengkap Hari Ini",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryInk
                            )
                            Text(
                                text = "+ Nabati & Buah",
                                fontSize = 12.sp,
                                color = SecondaryText
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ComplementCard(
                                title = "Tempe Bacem",
                                category = "Nabati",
                                iconRes = R.drawable.ic_food_nabati,
                                iconTint = PlantAccent,
                                modifier = Modifier.weight(1f)
                            )
                            ComplementCard(
                                title = "Pepaya Potong",
                                category = "Buah",
                                iconRes = R.drawable.ic_food_buah,
                                iconTint = FruitAccent,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Bottom Action Buttons: Catat Lagi | Hapus | Ubah
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .height(44.dp)
                                .softShadow(CircleShape, 6.dp, 0.08f)
                                .clip(CircleShape)
                                .background(SurfaceWhite)
                                .clickable {
                                    nutriTrackViewModel.insertRecord(
                                        foodName = currentRecord.foodName,
                                        mealTime = currentRecord.mealTime,
                                        foodGroup = currentRecord.foodGroup,
                                        portion = currentRecord.portion,
                                        portionUnit = currentRecord.portionUnit,
                                        notes = currentRecord.notes
                                    )
                                    Toast.makeText(context, "Catatan berhasil diduplikasi ke hari ini", Toast.LENGTH_SHORT).show()
                                    onNavigateBack()
                                }
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_replay),
                                contentDescription = "Catat Lagi",
                                tint = PrimaryInk,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Catat Lagi",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = PrimaryInk
                            )
                        }

                        CircleIconButton(
                            onClick = { showDeleteDialog = true },
                            size = 44.dp,
                            containerColor = DestructiveWash,
                            elevation = 0.dp
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus",
                                tint = OnDestructiveWash,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .greenGlow(CircleShape, 10.dp)
                                .clip(CircleShape)
                                .background(BrandGreen)
                                .clickable { onNavigateToEdit(recordId) },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Ubah",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Ubah",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = SurfaceWhite,
            title = { Text("Hapus Catatan Ini?", fontWeight = FontWeight.Bold, color = PrimaryInk) },
            text = { Text("Apakah Anda yakin ingin menghapus '${currentRecord.foodName}'?", color = SecondaryText) },
            confirmButton = {
                TextButton(
                    onClick = {
                        nutriTrackViewModel.deleteRecord(currentRecord)
                        Toast.makeText(context, "Catatan '${currentRecord.foodName}' dihapus", Toast.LENGTH_SHORT).show()
                        showDeleteDialog = false
                        onNavigateBack()
                    }
                ) {
                    Text("Hapus", color = DestructiveRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal", color = PrimaryInk)
                }
            }
        )
    }
}

@Composable
private fun DetailMetricTile(
    label: String,
    value: String,
    alpha: Float,
    modifier: Modifier = Modifier
) {
    MintCard(
        modifier = modifier.height(70.dp),
        shape = RoundedCornerShape(18.dp),
        alpha = alpha
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = BrandGreenText)
            Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = PrimaryInk)
        }
    }
}

@Composable
private fun ComplementCard(
    title: String,
    category: String,
    iconRes: Int,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    NutriCard(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        elevation = 6.dp,
        shadowAlpha = 0.05f
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(HighlightFill.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryInk,
                    lineHeight = 16.sp
                )
                Text(
                    text = category,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = BrandGreenText,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(HighlightFill)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}
