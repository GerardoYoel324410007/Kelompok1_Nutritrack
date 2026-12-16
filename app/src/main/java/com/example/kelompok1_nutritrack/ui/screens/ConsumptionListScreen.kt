package com.example.kelompok1_nutritrack.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kelompok1_nutritrack.R
import com.example.kelompok1_nutritrack.data.local.FoodRecordEntity
import com.example.kelompok1_nutritrack.data.model.FoodGroup
import com.example.kelompok1_nutritrack.data.model.MealTime
import com.example.kelompok1_nutritrack.ui.components.*
import com.example.kelompok1_nutritrack.ui.theme.*
import com.example.kelompok1_nutritrack.ui.viewmodel.NutriTrackViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ConsumptionListScreen(
    nutriTrackViewModel: NutriTrackViewModel,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToForm: (Long?) -> Unit,
    onNavigateToDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val records by nutriTrackViewModel.filteredFoodRecords.collectAsState()
    val searchQuery by nutriTrackViewModel.searchQuery.collectAsState()
    val selectedDate by nutriTrackViewModel.selectedDate.collectAsState()
    val selectedMealTimeFilter by nutriTrackViewModel.selectedMealTimeFilter.collectAsState()
    val selectedFoodGroupFilter by nutriTrackViewModel.selectedFoodGroupFilter.collectAsState()

    var recordToDelete by remember { mutableStateOf<FoodRecordEntity?>(null) }

    val formattedDateSubtitle = remember(selectedDate) {
        if (selectedDate.isEmpty()) {
            "Semua Tanggal"
        } else {
            try {
                val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(selectedDate)
                if (parsed != null) {
                    SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID")).format(parsed)
                } else selectedDate
            } catch (_: Exception) {
                SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID")).format(Date())
            }
        }
    }

    val distinctGroupsCount = remember(records) {
        records.map { it.foodGroup }.distinct().size
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 120.dp)
        ) {
            // ===== Header Gradien Hijau dengan Curve Canvas =====
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    GradientHeader(
                        bottomRadius = 0.dp,
                        showOrnament = false
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 44.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Riwayat Makan",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.4).sp,
                                    color = Color.White
                                )
                                Text(
                                    text = formattedDateSubtitle,
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }

                            val isAllDates = selectedDate.isEmpty()
                            Row(
                                modifier = Modifier
                                    .height(32.dp)
                                    .softShadow(CircleShape, 4.dp, 0.08f)
                                    .clip(CircleShape)
                                    .background(if (isAllDates) HighlightFill else Color.White)
                                    .clickable {
                                        if (isAllDates) {
                                            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                            nutriTrackViewModel.onDateSelected(today)
                                        } else {
                                            nutriTrackViewModel.onDateSelected("")
                                        }
                                    }
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_calendar_month),
                                    contentDescription = "Semua Tanggal",
                                    tint = if (isAllDates) BrandGreenInk else PrimaryInk,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Semua Tanggal",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isAllDates) BrandGreenInk else PrimaryInk
                                )
                            }
                        }
                    }

                    // Rounded top sheet overlapping bottom of header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .height(24.dp)
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                            .background(CanvasBg)
                    )
                }
            }

            // ===== Date Strip + Search + Filter Rows =====
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    WeeklyDateStrip(
                        selectedDate = selectedDate,
                        onDateSelected = { nutriTrackViewModel.onDateSelected(it) }
                    )

                    // Pill Search Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .softShadow(CircleShape, 6.dp, 0.05f)
                            .clip(CircleShape)
                            .background(SurfaceWhite)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Cari",
                            tint = SecondaryText,
                            modifier = Modifier.size(20.dp)
                        )
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Cari nama makanan...",
                                    fontSize = 14.sp,
                                    color = SecondaryText
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { nutriTrackViewModel.onSearchQueryChanged(it) },
                                singleLine = true,
                                cursorBrush = SolidColor(BrandGreen),
                                textStyle = TextStyle(
                                    fontSize = 14.sp,
                                    color = PrimaryInk
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Filter Baris 1: Kelompok Pangan (Semua + 5 Kelompok)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NutriChip(
                            text = "Semua (${records.size})",
                            selected = selectedFoodGroupFilter == null,
                            onClick = { nutriTrackViewModel.onFoodGroupFilterChanged(null) },
                            unselectedColor = HighlightFill.copy(alpha = 0.65f),
                            unselectedTextColor = BrandGreenText
                        )

                        FoodGroup.entries.forEach { group ->
                            val isSelected = selectedFoodGroupFilter == group.name
                            NutriChip(
                                text = group.label,
                                selected = isSelected,
                                onClick = {
                                    nutriTrackViewModel.onFoodGroupFilterChanged(if (isSelected) null else group.name)
                                },
                                unselectedColor = HighlightFill.copy(alpha = 0.65f),
                                unselectedTextColor = BrandGreenText
                            )
                        }
                    }

                    // Filter Baris 2: Waktu Makan (mini pill putih)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MealTime.entries.forEach { meal ->
                            val isSelected = selectedMealTimeFilter == meal.name
                            Text(
                                text = meal.label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) Color.White else MutedOnCanvas,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isSelected) BrandGreen else SurfaceWhite)
                                    .clickable {
                                        nutriTrackViewModel.onMealTimeFilterChanged(if (isSelected) null else meal.name)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // ===== Daftar Catatan =====
            if (records.isEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                        StitchEmptyStateCard()
                    }
                }
            } else {
                items(records, key = { it.id }) { record ->
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        SwipeableMealCard(
                            record = record,
                            onClick = { onNavigateToDetail(record.id) },
                            onEdit = { onNavigateToForm(record.id) },
                            onDelete = { recordToDelete = record }
                        )
                    }
                }
            }

            // ===== Banner Jurnal Hari Ini =====
            item {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(top = 4.dp)
                ) {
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
                                painter = painterResource(id = R.drawable.img_journal),
                                contentDescription = "Jurnal Hari Ini",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(SurfaceWhite)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Jurnal Hari Ini",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PrimaryInk
                                )
                                Text(
                                    text = "${records.size} catatan • $distinctGroupsCount/5 kelompok pangan",
                                    fontSize = 13.sp,
                                    color = MutedOnCanvas
                                )
                            }
                        }
                    }
                }
            }
        }

        NutriFloatingBottomBar(
            selectedRoute = "list",
            onNavigateToRoute = { route -> if (route == "dashboard") onNavigateToDashboard() },
            onAddClick = { onNavigateToForm(null) },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (recordToDelete != null) {
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            containerColor = SurfaceWhite,
            title = { Text("Hapus Catatan Makanan?", fontWeight = FontWeight.Bold, color = PrimaryInk) },
            text = { Text("Apakah Anda yakin ingin menghapus '${recordToDelete?.foodName}' dari riwayat?", color = SecondaryText) },
            confirmButton = {
                TextButton(
                    onClick = {
                        recordToDelete?.let {
                            nutriTrackViewModel.deleteRecord(it)
                            Toast.makeText(context, "Catatan '${it.foodName}' dihapus", Toast.LENGTH_SHORT).show()
                        }
                        recordToDelete = null
                    }
                ) {
                    Text("Hapus", color = DestructiveRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToDelete = null }) {
                    Text("Batal", color = PrimaryInk)
                }
            }
        )
    }
}
