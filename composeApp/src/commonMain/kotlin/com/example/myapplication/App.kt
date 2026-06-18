package com.example.myapplication

import androidx.compose.runtime.Composable
import com.example.myapplication.di.appModule
import com.example.myapplication.navigation.NavGraph
import org.koin.compose.KoinApplication

@Composable
fun App() {
    KoinApplication(
        application = {
            modules(appModule)
        }
    ) {
        NavGraph()
    }
}