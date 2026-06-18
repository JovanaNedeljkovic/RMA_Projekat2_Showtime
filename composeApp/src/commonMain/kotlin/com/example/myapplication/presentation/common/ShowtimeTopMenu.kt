package com.example.myapplication.presentation.common

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ShowtimeTopMenu(
    showBack: Boolean = false,
    onBack: () -> Unit = {},
    showHome: Boolean = true,
    onHome: () -> Unit = {},
    showFavorites: Boolean = true,
    onFavorites: () -> Unit = {},
    showWatchlist: Boolean = true,
    onWatchlist: () -> Unit = {},
    showProfile: Boolean = true,
    onProfile: () -> Unit = {},
    showFilter: Boolean = false,
    onFilter: () -> Unit = {},
    showQuiz: Boolean = false,
    onQuiz: () -> Unit = {}
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState())
    ) {
        if (showBack) {
            TextButton(onClick = onBack) {
                Text("Nazad")
            }
        }

        if (showHome) {
            TextButton(onClick = onHome) {
                Text("Početna")
            }
        }

        if (showFavorites) {
            TextButton(onClick = onFavorites) {
                Text("Omiljeni")
            }
        }

        if (showWatchlist) {
            TextButton(onClick = onWatchlist) {
                Text("Lista za gledanje")
            }
        }

        if (showProfile) {
            TextButton(onClick = onProfile) {
                Text("Profil")
            }
        }

        if (showFilter) {
            TextButton(onClick = onFilter) {
                Text("Filter")
            }
        }

        if (showQuiz) {
            TextButton(onClick = onQuiz) {
                Text("Pokreni kviz")
            }
        }
    }
}