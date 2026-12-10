package com.example.kelompok1_nutritrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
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
 * Bottom bar mengambang sesuai desain: pill gelap #1E241C (tinggi 58dp, radius penuh),
 * tab aktif = pill hijau #277D1D berisi ikon + label bertumpuk, FAB hijau 48dp di tengah.
 */
@Composable
fun NutriFloatingBottomBar(
    selectedRoute: String,
    onNavigateToRoute: (String) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val barShape = RoundedCornerShape(999.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .softShadow(barShape, elevation = 16.dp, alpha = 0.28f)
                .clip(barShape)
                .background(PrimaryInk)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTab(
                label = "Beranda",
                iconRes = R.drawable.ic_food_sayur,
                selected = selectedRoute == "dashboard",
                onClick = { onNavigateToRoute("dashboard") },
                modifier = Modifier.weight(1f)
            )

            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .greenGlow(CircleShape, 8.dp)
                        .clip(CircleShape)
                        .background(BrandGreen)
                        .clickable { onAddClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Catat Makanan",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            NavTab(
                label = "Riwayat",
                iconRes = R.drawable.ic_nav_riwayat,
                selected = selectedRoute == "list",
                onClick = { onNavigateToRoute("list") },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NavTab(
    label: String,
    iconRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .height(42.dp)
                .clip(CircleShape)
                .background(if (selected) BrandGreen else Color.Transparent)
                .clickable { onClick() }
                .padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = if (selected) Color.White else Color.White.copy(alpha = 0.64f),
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                fontSize = 11.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.Medium,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.64f)
            )
        }
    }
}
