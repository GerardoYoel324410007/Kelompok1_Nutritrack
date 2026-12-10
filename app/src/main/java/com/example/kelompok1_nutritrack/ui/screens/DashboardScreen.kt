package com.example.kelompok1_nutritrack.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.kelompok1_nutritrack.R
import com.example.kelompok1_nutritrack.data.model.FoodGroup
import com.example.kelompok1_nutritrack.data.model.MealTime
import com.example.kelompok1_nutritrack.data.model.NutritionReference
import com.example.kelompok1_nutritrack.domain.NutriTrackLogic
import com.example.kelompok1_nutritrack.ui.components.*
import com.example.kelompok1_nutritrack.ui.theme.*
import com.example.kelompok1_nutritrack.ui.viewmodel.AuthViewModel
import com.example.kelompok1_nutritrack.ui.viewmodel.NutriTrackViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    authViewModel: AuthViewModel,
    nutriTrackViewModel: NutriTrackViewModel,
    onNavigateToForm: () -> Unit,
    onNavigateToList: () -> Unit,
    onNavigateToLogin: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val metrics by nutriTrackViewModel.dashboardMetrics.collectAsState()

    var showAccountSheet by remember { mutableStateOf(false) }
    var showUrtGuideSheet by remember { mutableStateOf(false) }

    val rawName = currentUser?.displayName?.substringBefore(" ") ?: "Gerardo"
    val firstName = if (rawName.endsWith("!")) rawName else "$rawName!"
    val photoUrl = currentUser?.photoUrl
    val todayLabel = remember {
        SimpleDateFormat("EEE, d MMM yyyy", Locale("id", "ID")).format(Date())
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 120.dp)
        ) {
            // ===== Header gradien + Hero card yang menumpuk secara dinamis =====
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    GradientHeader {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 46.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                // Pill logo NutriTrack
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .padding(horizontal = 10.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_food_sayur),
                                        contentDescription = null,
                                        tint = BrandGreenInk,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "NutriTrack",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = BrandGreenInk
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Halo,\n$firstName",
                                    fontSize = 24.sp,
                                    lineHeight = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.4).sp,
                                    color = Color.White
                                )
                                Text(
                                    text = todayLabel,
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                CircleIconButton(onClick = { showUrtGuideSheet = true }) {
                                    Text("?", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = PrimaryInk)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .softShadow(CircleShape, 6.dp)
                                        .clip(CircleShape)
                                        .clickable { showAccountSheet = true }
                                        .background(Color.White.copy(alpha = 0.6f))
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(HighlightFill),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val avatarModifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                    if (photoUrl != null) {
                                        AsyncImage(
                                            model = photoUrl,
                                            contentDescription = "Avatar",
                                            contentScale = ContentScale.Crop,
                                            modifier = avatarModifier
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(id = R.drawable.avatar_gerardo),
                                            contentDescription = "Avatar",
                                            modifier = avatarModifier
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Hero card "Isi Piringku" menumpuk bagian bawah header tanpa menimpa tanggal
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .overlapTop(28.dp)
                            .padding(horizontal = 20.dp)
                    ) {
                        HeroPlateCard(
                            distinctGroupsCount = metrics.distinctGroupsCount,
                            diversityStatus = metrics.diversityStatus,
                            loggedGroups = FoodGroup.entries.filter { (metrics.groupPortionsMap[it] ?: 0.0) > 0.0 }
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // ===== 3 kartu statistik mint =====
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCard(
                            modifier = Modifier.weight(1f),
                            alpha = 0.8f,
                            iconRes = R.drawable.ic_edit_note,
                            value = "${metrics.totalRecords}",
                            label = "Catatan"
                        )
                        MintCard(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            alpha = 0.45f
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Tersering", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = BrandGreenText)
                                val label = metrics.mostFrequentGroupLabel
                                    .takeIf { it.isNotBlank() && it != "—" && it != "-" }
                                    ?.let { full -> FoodGroup.entries.find { it.label == full }?.shortLabel() ?: full }
                                    ?: "—"
                                StatusPill(text = label, showDot = false, fontSize = 12.sp)
                            }
                        }
                        StatCard(
                            modifier = Modifier.weight(1f),
                            alpha = 0.45f,
                            iconRes = R.drawable.ic_restaurant,
                            value = NutriTrackLogic.formatPorsi(metrics.totalPortions),
                            label = "Porsi",
                            labelColor = BrandGreenText
                        )
                    }

                    // ===== Waktu Makan =====
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Waktu Makan",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.3).sp,
                            color = PrimaryInk
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MealTime.entries.forEach { meal ->
                                val count = metrics.mealTimeCounts[meal] ?: 0
                                MealTimeCard(
                                    meal = meal,
                                    count = count,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // ===== Tren 7 Hari =====
                    NutriCard(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 16.dp)) {
                            WeeklyTrendChart(
                                weeklyTrend = metrics.weeklyTrend,
                                streakDays = metrics.streakDays
                            )
                        }
                    }

                    // ===== Disclaimer =====
                    NutriCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = CircleShape,
                        elevation = 4.dp,
                        shadowAlpha = 0.05f
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "Info",
                                tint = SecondaryText,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Bersifat edukatif, bukan diagnosis klinis.",
                                fontSize = 12.sp,
                                color = SecondaryText
                            )
                        }
                    }
                }
            }
        }

        NutriFloatingBottomBar(
            selectedRoute = "dashboard",
            onNavigateToRoute = { route -> if (route == "list") onNavigateToList() },
            onAddClick = onNavigateToForm,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showAccountSheet) {
        AccountBottomSheet(
            user = currentUser,
            onLogout = {
                authViewModel.signOut()
                onNavigateToLogin()
            },
            onDismissRequest = { showAccountSheet = false }
        )
    }

    if (showUrtGuideSheet) {
        UrtGuideBottomSheet(
            onDismissRequest = { showUrtGuideSheet = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroPlateCard(
    distinctGroupsCount: Int,
    diversityStatus: String,
    loggedGroups: List<FoodGroup>
) {
    NutriCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = 16.dp,
        shadowAlpha = 0.10f
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Isi Piringku",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp,
                    color = PrimaryInk
                )
                StatusPill(text = diversityStatus)
            }

            DiversityArcGauge(distinctGroupsCount = distinctGroupsCount)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FoodGroup.entries.forEach { group ->
                    FoodGroupBadge(group = group, active = group in loggedGroups, size = 36.dp)
                }
            }

            val missing = FoodGroup.entries.filter { it !in loggedGroups }
            MintCard(
                modifier = Modifier.fillMaxWidth(),
                alpha = 1f
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_lengkapi_figure),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (missing.isEmpty()) "Piringmu lengkap hari ini!" else "Lengkapi hari ini:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = PrimaryInk
                        )
                        if (missing.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                missing.take(3).forEach { group ->
                                    Row(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color.White)
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = NutritionReference.getCategoryDrawableRes(group)),
                                            contentDescription = null,
                                            tint = group.accentColor(),
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            text = "+ ${group.shortLabel()}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = PrimaryInk,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier,
    alpha: Float,
    iconRes: Int,
    value: String,
    label: String,
    labelColor: Color = PrimaryInk
) {
    MintCard(modifier = modifier.fillMaxHeight(), alpha = alpha) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .softShadow(CircleShape, 3.dp, 0.06f)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = label,
                    tint = BrandGreenInk,
                    modifier = Modifier.size(15.dp)
                )
            }
            Column {
                Text(value, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = PrimaryInk)
                Text(label, fontSize = 12.sp, color = labelColor)
            }
        }
    }
}

@Composable
private fun MealTimeCard(meal: MealTime, count: Int, modifier: Modifier = Modifier) {
    val active = count > 0
    NutriCard(
        modifier = modifier.height(106.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = 6.dp,
        shadowAlpha = 0.06f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (active) HighlightFill else NeutralChip),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = NutritionReference.getMealTimeDrawableRes(meal)),
                    contentDescription = meal.label,
                    tint = meal.accentColor(),
                    modifier = Modifier.size(17.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = when (meal) {
                        MealTime.SARAPAN -> "Sarapan"
                        MealTime.MAKAN_SIANG -> "Siang"
                        MealTime.MAKAN_MALAM -> "Malam"
                        MealTime.CAMILAN -> "Camilan"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    color = PrimaryInk
                )
                Text(text = "${count}×", fontSize = 11.sp, color = SecondaryText)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(if (active) BrandGreen else NeutralChip)
            )
        }
    }
}
