package com.example.myapplication.presentation.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.presentation.common.ShowtimeTopMenu
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.viewmodel.koinViewModel

private val ACTION_BUTTON_COLOR = Color(0xFF6A1B9A)

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onHome: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenWatchlist: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: ProfileViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                ProfileEffect.NavigateToAuth -> onLoggedOut()
            }
        }
    }

    when {
        state.isLoading -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
            }
        }

        else -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Profil",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                ShowtimeTopMenu(
                    showBack = false,
                    showHome = true,
                    onHome = onHome,
                    showFavorites = true,
                    onFavorites = onOpenFavorites,
                    showWatchlist = true,
                    onWatchlist = onOpenWatchlist,
                    showProfile = false,
                    showFilter = false,
                    showQuiz = false
                )

                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ACTION_BUTTON_COLOR,
                        contentColor = Color.White
                    )
                ) {
                    Text("Nazad")
                }

                if (state.error != null) {
                    Text(
                        text = state.error.orEmpty(),
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Korisnik",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text("Ime i prezime: ${state.user?.fullName.orEmpty()}")
                        Text("Korisničko ime: ${state.user?.username.orEmpty()}")
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Statistika",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text("Omiljeni filmovi: ${state.favoriteCount}")
                        Text("Lista za gledanje: ${state.watchlistCount}")
                        Text("Najbolji rezultat u kvizu: ${state.bestQuizScore}")
                        Text("Broj odigranih kvizova: ${state.quizPlayCount}")
                    }
                }

                Button(
                    onClick = {
                        viewModel.onIntent(ProfileIntent.LogoutClicked)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ACTION_BUTTON_COLOR,
                        contentColor = Color.White
                    )
                ) {
                    Text("Odjavi se")
                }
            }
        }
    }
}