package com.example.kelompok1_nutritrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kelompok1_nutritrack.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Strip 7 hari sesuai desain Riwayat Makan: 7 kapsul berjajar rata, hari non-aktif putih 60dp,
 * hari aktif hijau solid (#277D1D) lebih tinggi 70dp dengan titik putih di bawah angka.
 */
@Composable
fun WeeklyDateStrip(
    selectedDate: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val daysList = remember {
        val sdfKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val sdfDay = SimpleDateFormat("EEE", Locale("id", "ID"))
        val sdfNum = SimpleDateFormat("d", Locale.getDefault())
        val calendar = Calendar.getInstance()
        (6 downTo 0).map { offset ->
            val cal = calendar.clone() as Calendar
            cal.add(Calendar.DAY_OF_YEAR, -offset)
            val dateObj = cal.time
            Triple(
                sdfKey.format(dateObj),
                sdfDay.format(dateObj).replace(".", "").take(3),
                sdfNum.format(dateObj)
            )
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        daysList.forEach { (dateKey, dayName, dayNum) ->
            val isSelected = selectedDate == dateKey
            val pillShape = RoundedCornerShape(24.dp)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(if (isSelected) 70.dp else 60.dp)
                    .then(
                        if (isSelected) Modifier.greenGlow(pillShape, 8.dp)
                        else Modifier.softShadow(pillShape, 4.dp, 0.05f)
                    )
                    .clip(pillShape)
                    .background(if (isSelected) BrandGreen else SurfaceWhite)
                    .clickable { onDateSelected(dateKey) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = dayName,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isSelected) Color.White.copy(alpha = 0.85f) else SecondaryText,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = dayNum,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else PrimaryInk
                )
                if (isSelected) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
        }
    }
}
