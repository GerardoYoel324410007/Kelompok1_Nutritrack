package com.example.kelompok1_nutritrack.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.example.kelompok1_nutritrack.R
import com.example.kelompok1_nutritrack.ui.components.NutriCard
import com.example.kelompok1_nutritrack.ui.components.greenGlow
import com.example.kelompok1_nutritrack.ui.components.softShadow
import com.example.kelompok1_nutritrack.ui.theme.*
import com.example.kelompok1_nutritrack.ui.viewmodel.AuthViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val webClientId = "69074225456-37ma6ctl9pum77i9osq33etddue4c21c.apps.googleusercontent.com"

    fun handleGoogleSignIn() {
        val activity = context as? Activity ?: return
        isLoading = true
        errorMessage = null

        coroutineScope.launch {
            try {
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val credentialManager = CredentialManager.create(activity)
                val result = credentialManager.getCredential(activity, request)

                val credential = result.credential
                val googleCredential = GoogleAuthProvider.getCredential(credential.data.getString("com.google.android.libraries.identity.googleid.BUNDLE_KEY_ID_TOKEN"), null)

                com.google.firebase.auth.FirebaseAuth.getInstance()
                    .signInWithCredential(googleCredential)
                    .addOnCompleteListener(activity) { task ->
                        isLoading = false
                        if (task.isSuccessful) {
                            task.result?.user?.let { user ->
                                authViewModel.onSignInSuccess(user)
                                onLoginSuccess()
                            }
                        } else {
                            errorMessage = task.exception?.localizedMessage ?: "Gagal masuk dengan Google"
                        }
                    }
            } catch (e: Exception) {
                isLoading = false
                errorMessage = e.localizedMessage ?: "Terjadi kesalahan saat otentikasi"
            }
        }
    }

    Scaffold(
        containerColor = CanvasBg
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = HighlightFill,
                    modifier = Modifier
                        .size(84.dp)
                        .softShadow(CircleShape, 10.dp, 0.08f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_food_sayur),
                            contentDescription = "Logo NutriTrack",
                            tint = BrandGreen,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                }

                Text(
                    text = "NutriTrack",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryInk
                )

                Text(
                    text = "Edukasi Gizi Seimbang & Keragaman Pangan",
                    fontSize = 14.sp,
                    color = SecondaryText,
                    textAlign = TextAlign.Center
                )
            }

            NutriCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = 12.dp,
                shadowAlpha = 0.08f
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Selamat Datang!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryInk
                    )

                    Text(
                        text = "Masuk dengan akun Google Anda atau lanjutkan sebagai Tamu untuk memantau keragaman gizi harian.",
                        fontSize = 13.sp,
                        color = SecondaryText,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            fontSize = 12.sp,
                            color = DestructiveRed,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (isLoading) {
                        CircularProgressIndicator(color = BrandGreen)
                    } else {
                        Button(
                            onClick = { handleGoogleSignIn() },
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandGreen,
                                contentColor = SurfaceWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .greenGlow(CircleShape, 8.dp)
                        ) {
                            Text(
                                text = "Masuk dengan Google",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Tombol Masuk sebagai Tamu (Mode Offline)
                        Button(
                            onClick = { onLoginSuccess() },
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HighlightFill,
                                contentColor = BrandGreenText
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = "Masuk sebagai Tamu (Mode Offline)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            NutriCard(
                shape = CircleShape,
                elevation = 4.dp,
                shadowAlpha = 0.05f,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Disclaimer",
                        tint = SecondaryText,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Bersifat edukatif, bukan diagnosis klinis.",
                        fontSize = 12.sp,
                        color = SecondaryText
                    )
                }
            }
        }
    }
}
