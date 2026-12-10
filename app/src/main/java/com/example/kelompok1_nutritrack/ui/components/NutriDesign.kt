package com.example.kelompok1_nutritrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kelompok1_nutritrack.R
import com.example.kelompok1_nutritrack.data.model.FoodGroup
import com.example.kelompok1_nutritrack.data.model.MealTime
import com.example.kelompok1_nutritrack.data.model.NutritionReference
import com.example.kelompok1_nutritrack.ui.theme.*

// =====================================================================
// Komponen dasar sistem desain NutriTrack (diturunkan dari desain SVG)
//  - Bayangan lembut ber-tint ink (#1E241C, alpha 4–8%) tanpa border
//  - Header gradien hijau #277D1D → #1F6817 dengan sudut bawah 24dp
//  - Kartu putih radius 18–24dp, kartu mint #EBF9E3 radius 20–24dp
//  - Chip/pill penuh membulat
// =====================================================================

/** Menarik elemen ke atas menumpuk elemen sebelumnya tanpa meninggalkan ruang kosong di bawah. */
fun Modifier.overlapTop(overlap: Dp): Modifier = this.layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val overlapPx = overlap.roundToPx()
    val height = (placeable.height - overlapPx).coerceAtLeast(0)
    layout(placeable.width, height) {
        placeable.placeRelative(0, -overlapPx)
    }
}

/** Bayangan lembut khas desain (drop shadow ink 1E241C, alpha rendah, blur besar). */
fun Modifier.softShadow(
    shape: Shape,
    elevation: Dp = 10.dp,
    alpha: Float = 0.10f
): Modifier = this.shadow(
    elevation = elevation,
    shape = shape,
    clip = false,
    ambientColor = PrimaryInk.copy(alpha = alpha * 0.6f),
    spotColor = PrimaryInk.copy(alpha = alpha)
)

/** Bayangan hijau berpendar (dipakai pada tombol utama / FAB). */
fun Modifier.greenGlow(shape: Shape, elevation: Dp = 10.dp): Modifier = this.shadow(
    elevation = elevation,
    shape = shape,
    clip = false,
    ambientColor = GaugeGreen.copy(alpha = 0.35f),
    spotColor = GaugeGreen.copy(alpha = 0.45f)
)

/** Kartu putih tanpa border dengan bayangan lembut. */
@Composable
fun NutriCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    color: Color = SurfaceWhite,
    elevation: Dp = 10.dp,
    shadowAlpha: Float = 0.08f,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .then(if (elevation > 0.dp) Modifier.softShadow(shape, elevation, shadowAlpha) else Modifier)
            .clip(shape)
            .background(color)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        content = content
    )
}

/** Kartu mint (#EBF9E3) — dipakai untuk banner info, metrik, URT. */
@Composable
fun MintCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    alpha: Float = 0.8f,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(HighlightFill.copy(alpha = alpha)),
        content = content
    )
}

/** Header gradien hijau dengan ornamen daun samar dan sudut bawah membulat. */
@Composable
fun GradientHeader(
    modifier: Modifier = Modifier,
    bottomRadius: Dp = 24.dp,
    showOrnament: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(bottomStart = bottomRadius, bottomEnd = bottomRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(HeaderGradient)
    ) {
        if (showOrnament) {
            Icon(
                painter = painterResource(id = R.drawable.bg_botanical_ornament),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 18.dp, y = (-8).dp)
                    .size(150.dp)
                    .alpha(0.08f)
            )
        }
        content()
    }
}

/** Tombol bulat putih 40dp dengan bayangan lembut (back, bantuan, edit). */
@Composable
fun CircleIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    containerColor: Color = SurfaceWhite,
    elevation: Dp = 6.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .size(size)
            .then(if (elevation > 0.dp) Modifier.softShadow(CircleShape, elevation, 0.10f) else Modifier)
            .clip(CircleShape)
            .background(containerColor)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
        content = content
    )
}

/** Pill status mint dengan titik (mis. "• Bervariasi"). */
@Composable
fun StatusPill(
    text: String,
    modifier: Modifier = Modifier,
    showDot: Boolean = true,
    leadingIcon: Painter? = null,
    leadingTint: Color = BrandGreenDeep,
    fontSize: TextUnit = 12.sp,
    background: Color = HighlightFill,
    contentColor: Color = BrandGreenText
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(background)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, tint = leadingTint, modifier = Modifier.size(14.dp))
        } else if (showDot) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(BrandGreenDeep)
            )
        }
        Text(text = text, fontSize = fontSize, fontWeight = FontWeight.Medium, color = contentColor)
    }
}

/** Chip pilihan (waktu makan, filter). Aktif = hijau solid, non-aktif = putih / mint. */
@Composable
fun NutriChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    unselectedColor: Color = SurfaceWhite,
    unselectedTextColor: Color = PrimaryInk,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    height: Dp = 32.dp,
    fontSize: TextUnit = 13.sp
) {
    val shape = CircleShape
    Row(
        modifier = modifier
            .height(height)
            .then(
                if (selected) Modifier.greenGlow(shape, 6.dp)
                else if (unselectedColor == SurfaceWhite) Modifier.softShadow(shape, 4.dp, 0.06f)
                else Modifier
            )
            .clip(shape)
            .background(if (selected) BrandGreen else unselectedColor)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        leading?.invoke()
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Medium,
            color = if (selected) Color.White else unselectedTextColor,
            maxLines = 1
        )
        trailing?.invoke()
    }
}

/** Judul seksi (mis. "Waktu Makan", "Kelompok Pangan *"). */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, required: Boolean = false) {
    Text(
        text = if (required) "$text *" else text,
        fontSize = 17.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp,
        color = PrimaryInk,
        modifier = modifier
    )
}

/** Label singkat kelompok pangan untuk badge. */
fun FoodGroup.shortLabel(): String = when (this) {
    FoodGroup.KARBOHIDRAT -> "Karbo"
    FoodGroup.PROTEIN_HEWANI -> "Hewani"
    FoodGroup.PROTEIN_NABATI -> "Nabati"
    FoodGroup.SAYURAN -> "Sayur"
    FoodGroup.BUAH -> "Buah"
}

fun FoodGroup.accentColor(): Color = when (this) {
    FoodGroup.KARBOHIDRAT -> CarbAccent
    FoodGroup.PROTEIN_HEWANI -> AnimalAccent
    FoodGroup.PROTEIN_NABATI -> PlantAccent
    FoodGroup.SAYURAN -> VeggieAccent
    FoodGroup.BUAH -> FruitAccent
}

fun MealTime.accentColor(): Color = when (this) {
    MealTime.SARAPAN -> CarbAccent
    MealTime.MAKAN_SIANG -> StreakOrange
    MealTime.MAKAN_MALAM -> VeggieAccent
    MealTime.CAMILAN -> FruitAccent
}

/** Badge lingkaran kelompok pangan dengan centang hijau bila sudah tercatat. */
@Composable
fun FoodGroupBadge(
    group: FoodGroup,
    active: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    showLabel: Boolean = true
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(modifier = Modifier.size(size + 4.dp)) {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(if (active) HighlightFill else NeutralChip),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = NutritionReference.getCategoryDrawableRes(group)),
                    contentDescription = group.label,
                    tint = group.accentColor(),
                    modifier = Modifier.size(size * 0.5f)
                )
            }
            if (active) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(size * 0.4f)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(1.5.dp)
                        .clip(CircleShape)
                        .background(BrandGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Tercatat",
                        tint = Color.White,
                        modifier = Modifier.size(size * 0.26f)
                    )
                }
            }
        }
        if (showLabel) {
            Text(
                text = group.shortLabel(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (active) PrimaryInk else SecondaryText
            )
        }
    }
}
