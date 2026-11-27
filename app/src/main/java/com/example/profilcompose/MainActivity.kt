package com.example.profilcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.profilcompose.ui.theme.ProfilComposeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProfilComposeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // MainActivity ne gère pas l'état : elle affiche le container
                    ProfileContainer(
                        onContactClick = { onContactClicked() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    private fun onContactClicked() {
        // TODO : ouvrir l'application mail
    }
}
