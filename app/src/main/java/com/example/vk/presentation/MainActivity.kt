package com.example.vk.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.vk.presentation.appdetails.AppDetailsScreen
import com.example.vk.presentation.applist.AppListScreen
import com.example.vk.presentation.theme.VKTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VKTheme {
                var selectedAppId by rememberSaveable { mutableStateOf<String?>(null) }
                val appId = selectedAppId
                if (appId == null) {
                    AppListScreen(onAppClick = { selectedAppId = it })
                } else {
                    AppDetailsScreen(
                        appId = appId,
                        onBackClick = { selectedAppId = null },
                    )
                }
            }
        }
    }
}
