package com.example.myapplication.presentation.movies

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.myapplication.core.image.ImageUrlBuilder
import com.example.myapplication.presentation.common.ShowtimeTopMenu
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val ACTION_BUTTON_COLOR = Color(0xFF6A1B9A)

@Composable
fun MovieDetailsScreen(
    movieId: String,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenWatchlist: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: MovieDetailsViewModel = koinViewModel(
        parameters = {
            parametersOf(movieId)
        }
    )
) {
    val state by viewModel.state.collectAsState()

    when {
        state.isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        state.error != null && state.movie == null -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Detalji filma",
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
                    showProfile = true,
                    onProfile = onOpenProfile,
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

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(state.error ?: "Nepoznata greška.")

                        Button(
                            onClick = { viewModel.loadMovie() },
                            modifier = Modifier.padding(top = 16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ACTION_BUTTON_COLOR,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Pokušaj ponovo")
                        }
                    }
                }
            }
        }

        state.movie != null -> {
            val movie = state.movie
            val backdropUrl = ImageUrlBuilder.backdrop(movie?.backdropPath)
            val posterUrl = ImageUrlBuilder.poster(movie?.posterPath)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Detalji filma",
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
                    showProfile = true,
                    onProfile = onOpenProfile,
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

                if (backdropUrl.isNotBlank()) {
                    AsyncImage(
                        model = backdropUrl,
                        contentDescription = movie?.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(MaterialTheme.shapes.medium),
                        contentScale = ContentScale.Crop
                    )
                } else if (posterUrl.isNotBlank()) {
                    AsyncImage(
                        model = posterUrl,
                        contentDescription = movie?.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .clip(MaterialTheme.shapes.medium),
                        contentScale = ContentScale.Crop
                    )
                }

                Text(
                    text = movie?.title.orEmpty(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { viewModel.toggleFavorite() },
                        enabled = !state.isUpdatingFavorite,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ACTION_BUTTON_COLOR,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            if (state.isFavorite) {
                                "Ukloni iz omiljenih"
                            } else {
                                "Dodaj u omiljene"
                            }
                        )
                    }

                    OutlinedButton(
                        onClick = { viewModel.toggleWatchlist() },
                        enabled = !state.isUpdatingWatchlist
                    ) {
                        Text(
                            if (state.isWatchlisted) {
                                "Ukloni iz liste"
                            } else {
                                "Dodaj u listu"
                            }
                        )
                    }
                }

                if (state.message != null) {
                    Text(
                        text = state.message.orEmpty(),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                if (state.error != null) {
                    Text(
                        text = state.error.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                if (!movie?.tagline.isNullOrBlank()) {
                    Text(
                        text = movie?.tagline.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Text(
                    text = "Godina: ${movie?.year ?: "-"} | Trajanje: ${movie?.runtime ?: "-"} min",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Text(
                    text = "IMDb: ${movie?.imdbRating ?: "-"} | TMDb: ${movie?.tmdbRating ?: "-"}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Žanrovi: ${movie?.genres?.joinToString(", ").orEmpty()}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Opis",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 12.dp)
                )

                Text(
                    text = movie?.overview.orEmpty().ifBlank { "Nema opisa." },
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Text(
                    text = "Glumci",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 12.dp)
                )

                if (movie?.cast.orEmpty().isEmpty()) {
                    Text(
                        text = "Nema podataka o glumcima.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                movie?.cast.orEmpty().forEach { actor ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val profileUrl = ImageUrlBuilder.profile(actor.profilePath)

                            if (profileUrl.isNotBlank()) {
                                AsyncImage(
                                    model = profileUrl,
                                    contentDescription = actor.name,
                                    modifier = Modifier
                                        .height(72.dp)
                                        .padding(end = 12.dp),
                                    contentScale = ContentScale.Crop
                                )
                            }

                            Column {
                                Text(
                                    text = actor.name,
                                    fontWeight = FontWeight.Bold
                                )

                                if (actor.department.isNotBlank()) {
                                    Text(
                                        text = actor.department,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}