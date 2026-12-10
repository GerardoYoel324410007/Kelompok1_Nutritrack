package com.example.kelompok1_nutritrack.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kelompok1_nutritrack.ui.theme.*

/**
 * Arc gauge 5 segmen sesuai desain: segmen aktif hijau bergradasi (#67D23B → #55B82C),
 * segmen non-aktif netral #E8ECE6, angka besar "3 / 5" + label "Kelompok".
 */
@Composable
fun DiversityArcGauge(
    distinctGroupsCount: Int,
    modifier: Modifier = Modifier
) {
    val totalSegments = 5
    val gapSweep = 13f
    val totalSweep = 180f
    val segmentSweep = (totalSweep - gapSweep * (totalSegments - 1)) / totalSegments
    val startAngle = 180f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(132.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Canvas(modifier = Modifier.size(width = 200.dp, height = 128.dp)) {
            val strokeWidth = 14.dp.toPx()
            val diameter = size.width - strokeWidth
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
            for (i in 0 until totalSegments) {
                val currentStart = startAngle + i * (segmentSweep + gapSweep)
                val color = when {
                    i >= distinctGroupsCount -> SurfaceMuted
                    i % 2 == 0 -> GaugeGreenLight
                    else -> GaugeGreen
                }
                drawArc(
                    color = color,
                    startAngle = currentStart,
                    sweepAngle = segmentSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 50.dp)
        ) {
            Text(
                text = "$distinctGroupsCount / 5",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                color = PrimaryInk
            )
            Text(
                text = "Kelompok",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = SecondaryText
            )
        }
    }
}
