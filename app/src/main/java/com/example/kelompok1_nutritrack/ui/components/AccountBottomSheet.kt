package com.example.kelompok1_nutritrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.kelompok1_nutritrack.ui.theme.*
import com.google.firebase.auth.FirebaseUser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountBottomSheet(
    user: FirebaseUser?,
    onLogout: () -> Unit,
    onDismissRequest: () -> Unit
) {
    val displayName = user?.displayName ?: "Pengguna NutriTrack"
    val email = user?.email ?: "email@domain.com"
    val photoUrl = user?.photoUrl
    val isVerified = user?.isEmailVerified ?: false
    val uid = user?.uid ?: "guest"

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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Profil Akun Google",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryInk
            )

            Surface(
                shape = CircleShape,
                color = HighlightFill,
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (photoUrl != null) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "Foto Profil",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Text(
                            text = displayName.take(1).uppercase(),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandGreenInk
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = HighlightFill.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = displayName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryInk
                    )
                    Text(
                        text = email,
                        fontSize = 13.sp,
                        color = SecondaryText
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isVerified) HighlightFill else CarbBg
                        ) {
                            Text(
                                text = if (isVerified) "✓ Email Terverifikasi" else "⚡ Sesi Aktif",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isVerified) AccentDeep else OnCarbBg,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "UID: ${uid.take(12)}...",
                        fontSize = 10.sp,
                        color = SecondaryText.copy(alpha = 0.7f)
                    )
                }
            }

            Button(
                onClick = {
                    onLogout()
                    onDismissRequest()
                },
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DestructiveWash,
                    contentColor = OnDestructiveWash
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Keluar (Logout)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
