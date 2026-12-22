package com.indra.catatin

import android.os.Bundle
import android.content.Context
import android.content.res.Configuration
import java.util.Locale
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import com.indra.catatin.ui.navigation.CatatinApp
import com.indra.catatin.ui.theme.CatatinTheme
import com.indra.catatin.ui.viewmodel.CatatinViewModel
import com.indra.catatin.ui.viewmodel.CatatinViewModelFactory

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(Locale.forLanguageTag("id-ID"))
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val model: CatatinViewModel = viewModel(factory = CatatinViewModelFactory(applicationContext))
            val state by model.uiState.collectAsStateWithLifecycle()
            CatatinTheme(darkTheme = state.darkMode) {
                CatatinApp(model)
            }
        }
    }
}
