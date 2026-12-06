package com.example.escolhacerta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.escolhacerta.data.AppContainer
import com.example.escolhacerta.navigation.AppNavigation
import com.example.escolhacerta.ui.theme.EscolhaCertaTheme

class MainActivity : ComponentActivity() {

    private val appContainer by lazy {
        AppContainer(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            // Sempre tema claro: as telas usam a paleta Oliva & Cobre fixa
            EscolhaCertaTheme(darkTheme = false) {
                AppNavigation(appContainer)
            }
        }
    }
}
