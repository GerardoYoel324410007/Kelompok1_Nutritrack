package com.example.kelompok1_nutritrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kelompok1_nutritrack.data.model.FoodGroup
import com.example.kelompok1_nutritrack.ui.theme.*

fun getFoodGroupColors(group: FoodGroup): Triple<androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color> = when (group) {
    FoodGroup.KARBOHIDRAT -> Triple(CarbAccent, CarbBg, OnCarbBg)
    FoodGroup.PROTEIN_HEWANI -> Triple(AnimalAccent, AnimalBg, OnAnimalBg)
    FoodGroup.PROTEIN_NABATI -> Triple(PlantAccent, PlantBg, OnPlantBg)
    FoodGroup.SAYURAN -> Triple(VeggieAccent, VeggieBg, OnVeggieBg)
    FoodGroup.BUAH -> Triple(FruitAccent, FruitBg, OnFruitBg)
}

@Composable
fun RequiredFieldLabel(text: String) {
    Text(
        text = buildAnnotatedString {
            append("$text ")
            withStyle(SpanStyle(color = DestructiveRed, fontWeight = FontWeight.Bold)) {
                append("*")
            }
        },
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = PrimaryInk
    )
}

@Composable
fun StitchEmptyStateCard(modifier: Modifier = Modifier) {
    val dashColor = SurfaceMuted
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = SurfaceWhite.copy(alpha = 0.5f),
                shape = RoundedCornerShape(16.dp)
            )
            .drawBehind {
                drawRoundRect(
                    color = dashColor,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                    ),
                    cornerRadius = CornerRadius(16.dp.toPx())
                )
            }
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = SurfaceMuted,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Belum ada makanan",
                        tint = PrimaryInk,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Belum Ada Catatan Makanan",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryInk
            )
            Text(
                text = "Isi formulir untuk mulai memantau keragaman pangan dan kualitas gizi harian Anda.",
                fontSize = 12.sp,
                color = SecondaryText,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}
