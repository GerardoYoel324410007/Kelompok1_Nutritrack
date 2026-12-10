package com.example.kelompok1_nutritrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.kelompok1_nutritrack.ui.navigation.NutriTrackNavGraph
import com.example.kelompok1_nutritrack.ui.theme.NutriTrackTheme
import com.example.kelompok1_nutritrack.ui.viewmodel.AuthViewModel
import com.example.kelompok1_nutritrack.ui.viewmodel.NutriTrackViewModel

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val nutriTrackViewModel: NutriTrackViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            NutriTrackTheme {
                NutriTrackNavGraph(
                    authViewModel = authViewModel,
                    nutriTrackViewModel = nutriTrackViewModel
                )
            }
        }
    }
}
