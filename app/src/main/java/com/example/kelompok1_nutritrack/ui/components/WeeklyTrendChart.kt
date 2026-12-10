package com.example.kelompok1_nutritrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kelompok1_nutritrack.R
import com.example.kelompok1_nutritrack.ui.theme.*

/**
 * Grafik batang 7 hari sesuai desain: track mint 20dp, isi hijau #277D1D (75% untuk hari lalu,
 * solid untuk hari ini) dengan tooltip gelap berisi skor di atas batang hari ini.
 */
@Composable
fun WeeklyTrendChart(
    weeklyTrend: List<Int>,
    streakDays: Int,
    modifier: Modifier = Modifier
) {
    val dayLabels = listOf("K", "J", "S", "M", "S", "S", "R")

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tren 7 Hari",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp,
                color = PrimaryInk
            )
            StatusPill(
                text = "$streakDays Hari Beruntun",
                leadingIcon = painterResource(id = R.drawable.ic_streak_flame),
                leadingTint = StreakOrange
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(124.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            weeklyTrend.take(7).forEachIndexed { index, score ->
                val barFraction = (score / 5.0f).coerceIn(0.12f, 1.0f)
                val isToday = index == weeklyTrend.take(7).lastIndex

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    if (isToday) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(PrimaryInk)
                                .padding(horizontal = 5.dp, vertical = 1.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$score",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .height(80.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(HighlightFill)
                            .padding(2.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(barFraction)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isToday) BrandGreen else BrandGreen.copy(alpha = 0.75f))
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = dayLabels.getOrElse(index) { "" },
                        fontSize = 12.sp,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                        color = if (isToday) PrimaryInk else SecondaryText
                    )
                }
            }
        }
    }
}
