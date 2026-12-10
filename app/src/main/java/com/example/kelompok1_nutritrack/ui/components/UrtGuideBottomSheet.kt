package com.example.kelompok1_nutritrack.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kelompok1_nutritrack.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UrtGuideBottomSheet(
    onDismissRequest: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Panduan URT Kemenkes RI",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryInk
            )
            Text(
                text = "Ukuran Rumah Tangga (URT) digunakan untuk menakar porsi makanan sehari-hari secara praktis:",
                fontSize = 13.sp,
                color = SecondaryText
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = HighlightFill.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("🌾 Karbohidrat: 1 Porsi ≈ ±100g nasi (¾ gelas / 2 centong)", fontSize = 12.sp, color = PrimaryInk)
                    Text("🍗 Protein Hewani: 1 Porsi ≈ 1 potong sedang ikan/daging (40g) / 1 telur (50g)", fontSize = 12.sp, color = PrimaryInk)
                    Text("🫘 Protein Nabati: 1 Porsi ≈ 2 potong sedang tempe (50g) / 1 tahu (100g)", fontSize = 12.sp, color = PrimaryInk)
                    Text("🥦 Sayur-sayuran: 1 Porsi ≈ 1 mangkok sedang / 1 gelas sayur matang (100g)", fontSize = 12.sp, color = PrimaryInk)
                    Text("🍎 Buah-buahan: 1 Porsi ≈ 1 buah pisang/apel / 1 potong pepaya (100-150g)", fontSize = 12.sp, color = PrimaryInk)
                }
            }

            Button(
                onClick = onDismissRequest,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandGreen,
                    contentColor = SurfaceWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Tutup Panduan", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
