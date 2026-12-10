package com.example.kelompok1_nutritrack.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kelompok1_nutritrack.data.local.FoodRecordEntity
import com.example.kelompok1_nutritrack.data.model.FoodGroup
import com.example.kelompok1_nutritrack.data.model.MealTime
import com.example.kelompok1_nutritrack.data.model.NutritionReference
import com.example.kelompok1_nutritrack.data.model.PortionUnit
import com.example.kelompok1_nutritrack.domain.NutriTrackLogic
import com.example.kelompok1_nutritrack.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun getGroupColors(groupName: String): Triple<Color, Color, Color> {
    val foodGroup = FoodGroup.entries.find { it.name == groupName } ?: FoodGroup.KARBOHIDRAT
    return when (foodGroup) {
        FoodGroup.KARBOHIDRAT -> Triple(CarbAccent, CarbBg, OnCarbBg)
        FoodGroup.PROTEIN_HEWANI -> Triple(AnimalAccent, AnimalBg, OnAnimalBg)
        FoodGroup.PROTEIN_NABATI -> Triple(PlantAccent, PlantBg, OnPlantBg)
        FoodGroup.SAYURAN -> Triple(VeggieAccent, VeggieBg, OnVeggieBg)
        FoodGroup.BUAH -> Triple(FruitAccent, FruitBg, OnFruitBg)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableMealCard(
    record: FoodRecordEntity,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val foodGroupObj = FoodGroup.entries.find { it.name == record.foodGroup } ?: FoodGroup.KARBOHIDRAT
    val mealTimeLabel = MealTime.entries.find { it.name == record.mealTime }?.label ?: record.mealTime
    val portionUnitObj = PortionUnit.entries.find { it.name == record.portionUnit } ?: PortionUnit.PORSI
    val timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(record.createdAt))
    val cardShape = RoundedCornerShape(18.dp)

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    onEdit()
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    onDelete()
                    false
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val isStartToEnd = dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd
            val bgColor = if (isStartToEnd) NeutralChip else DestructiveRed
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(cardShape)
                    .background(bgColor)
                    .padding(horizontal = 24.dp),
                contentAlignment = if (isStartToEnd) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = if (isStartToEnd) Icons.Default.Edit else Icons.Default.Delete,
                    contentDescription = if (isStartToEnd) "Ubah" else "Hapus",
                    tint = if (isStartToEnd) PrimaryInk else Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        },
        modifier = modifier
    ) {
        NutriCard(
            modifier = Modifier.fillMaxWidth(),
            shape = cardShape,
            elevation = 6.dp,
            shadowAlpha = 0.06f,
            onClick = onClick
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Ilustrasi 2D Kategori Makanan di dalam kotak mint 56dp
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(HighlightFill.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    val illustration2DRes = NutritionReference.get2DCategoryDrawableRes(foodGroupObj)
                    Image(
                        painter = painterResource(id = illustration2DRes),
                        contentDescription = foodGroupObj.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$timeText • $mealTimeLabel",
                            fontSize = 12.sp,
                            color = SecondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = foodGroupObj.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = BrandGreenText,
                            maxLines = 1,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(HighlightFill)
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }

                    Text(
                        text = record.foodName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "${NutriTrackLogic.formatPorsi(record.portion)} ${portionUnitObj.shortLabel}",
                        fontSize = 13.sp,
                        color = SecondaryText
                    )
                }
            }
        }
    }
}
