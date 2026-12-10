package com.example.kelompok1_nutritrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kelompok1_nutritrack.R
import com.example.kelompok1_nutritrack.data.model.FoodGroup
import com.example.kelompok1_nutritrack.data.model.NutritionReference
import com.example.kelompok1_nutritrack.data.model.PortionUnit
import com.example.kelompok1_nutritrack.domain.NutriTrackLogic
import com.example.kelompok1_nutritrack.ui.theme.*

/**
 * Stepper porsi sesuai desain: pill putih 56dp ber-bayangan, tombol minus netral (#F2F4F3),
 * nilai di tengah "1.0 Porsi Standar", tombol plus gelap (#1E241C). Di bawahnya chip satuan URT
 * dan kotak "URT Kemenkes" mint.
 */
@Composable
fun PortionStepperUrtBox(
    portionText: String,
    onPortionChange: (String) -> Unit,
    foodGroup: FoodGroup,
    selectedUnit: PortionUnit = PortionUnit.PORSI,
    onUnitChange: (PortionUnit) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val currentPortion = portionText.replace(",", ".").toDoubleOrNull() ?: 1.0
    val urtGuideText = NutritionReference.getUrtReference(foodGroup, currentPortion, selectedUnit)
    val pillShape = CircleShape

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Stepper pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .softShadow(pillShape, 8.dp, 0.06f)
                .clip(pillShape)
                .background(SurfaceWhite)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(NeutralChip)
                    .clickable {
                        val next = (currentPortion - 0.5).coerceAtLeast(0.5)
                        onPortionChange(NutriTrackLogic.formatPorsi(next))
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("−", fontWeight = FontWeight.SemiBold, fontSize = 20.sp, color = PrimaryInk)
            }

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = portionText,
                    onValueChange = onPortionChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    cursorBrush = SolidColor(BrandGreen),
                    textStyle = TextStyle(
                        textAlign = TextAlign.End,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = PrimaryInk
                    ),
                    modifier = Modifier.width(IntrinsicSize.Min).widthIn(min = 28.dp, max = 64.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = selectedUnit.label,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryInk,
                    maxLines = 1
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .softShadow(CircleShape, 6.dp, 0.18f)
                    .clip(CircleShape)
                    .background(PrimaryInk)
                    .clickable {
                        val next = (currentPortion + 0.5).coerceAtMost(10.0)
                        onPortionChange(NutriTrackLogic.formatPorsi(next))
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("+", fontWeight = FontWeight.SemiBold, fontSize = 20.sp, color = Color.White)
            }
        }

        // Chip satuan URT
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PortionUnit.entries.forEach { unit ->
                val isSelected = selectedUnit == unit
                Text(
                    text = unit.label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isSelected) Color.White else BrandGreenText,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isSelected) BrandGreen else HighlightFill.copy(alpha = 0.7f))
                        .clickable { onUnitChange(unit) }
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        // Kotak URT Kemenkes
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(HighlightFill.copy(alpha = 0.9f))
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_urt_book),
                contentDescription = "URT Kemenkes",
                tint = BrandGreenInk,
                modifier = Modifier.size(22.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = "URT Kemenkes",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryInk
                )
                Text(
                    text = urtGuideText,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = PrimaryInk
                )
            }
        }
    }
}
