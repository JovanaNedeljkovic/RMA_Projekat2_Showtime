package com.example.myapplication.presentation.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.myapplication.core.image.ImageUrlBuilder
import com.example.myapplication.domain.model.Movie
import com.example.myapplication.presentation.common.AppVerticalScrollbar
import com.example.myapplication.presentation.common.ShowtimeTopMenu
import org.koin.compose.viewmodel.koinViewModel

private const val COLLECTION_PAGE_SIZE = 10
private val ACTION_BUTTON_COLOR = Color(0xFF6A1B9A)

@Composable
fun FavoritesScreen(
    onBack: () -> Unit,
    onHome: () -> Unit,
    onOpenWatchlist: () -> Unit,
    onOpenProfile: () -> Unit,
    onMovieClick: (String) -> Unit,
    viewModel: FavoritesViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    MovieCollectionScreenContent(
        title = "Omiljeni filmovi",
        state = state,
        emptyText = "Nemate omiljene filmove.",
        removeText = "Ukloni iz omiljenih",
        onBack = onBack,
        onHome = onHome,
        onFavorites = {},
        onWatchlist = onOpenWatchlist,
        onProfile = onOpenProfile,
        onRetry = { viewModel.syncFavorites() },
        onMovieClick = onMovieClick,
        onRemoveClick = { movieId ->
            viewModel.removeFavorite(movieId)
        }
    )
}

@Composable
fun WatchlistScreen(
    onBack: () -> Unit,
    onHome: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenProfile: () -> Unit,
    onMovieClick: (String) -> Unit,
    viewModel: WatchlistViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    MovieCollectionScreenContent(
        title = "Lista za gledanje",
        state = state,
        emptyText = "Lista za gledanje je prazna.",
        removeText = "Ukloni iz liste",
        onBack = onBack,
        onHome = onHome,
        onFavorites = onOpenFavorites,
        onWatchlist = {},
        onProfile = onOpenProfile,
        onRetry = { viewModel.syncWatchlist() },
        onMovieClick = onMovieClick,
        onRemoveClick = { movieId ->
            viewModel.removeFromWatchlist(movieId)
        }
    )
}

@Composable
private fun MovieCollectionScreenContent(
    title: String,
    state: MovieCollectionState,
    emptyText: String,
    removeText: String,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onFavorites: () -> Unit,
    onWatchlist: () -> Unit,
    onProfile: () -> Unit,
    onRetry: () -> Unit,
    onMovieClick: (String) -> Unit,
    onRemoveClick: (String) -> Unit
) {
    val listState = rememberLazyListState()

    var filterVisible by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var minRatingText by rememberSaveable { mutableStateOf("") }
    var sortDescending by rememberSaveable { mutableStateOf(true) }
    var currentPage by rememberSaveable { mutableStateOf(0) }

    fun resetFilters() {
        searchQuery = ""
        minRatingText = ""
        sortDescending = true
        currentPage = 0
    }

    val filteredMovies = state.movies.filter { movie ->
        val matchesTitle = movie.title.contains(
            other = searchQuery,
            ignoreCase = true
        )

        val minRating = minRatingText.toDoubleOrNull() ?: 0.0
        val matchesRating = movie.rating >= minRating

        matchesTitle && matchesRating
    }

    val visibleMovies = if (sortDescending) {
        filteredMovies.sortedByDescending { movie -> movie.rating }
    } else {
        filteredMovies.sortedBy { movie -> movie.rating }
    }

    val totalPages = if (visibleMovies.isEmpty()) {
        1
    } else {
        ((visibleMovies.size - 1) / COLLECTION_PAGE_SIZE) + 1
    }

    val safePage = currentPage.coerceIn(0, totalPages - 1)

    val pagedMovies = visibleMovies
        .drop(safePage * COLLECTION_PAGE_SIZE)
        .take(COLLECTION_PAGE_SIZE)

    LaunchedEffect(currentPage, sortDescending) {
        listState.scrollToItem(0)
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            ShowtimeTopMenu(
                showBack = false,
                showHome = true,
                onHome = onHome,
                showFavorites = true,
                onFavorites = onFavorites,
                showWatchlist = true,
                onWatchlist = onWatchlist,
                showProfile = true,
                onProfile = onProfile,
                showFilter = false,
                showQuiz = false
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ACTION_BUTTON_COLOR,
                        contentColor = Color.White
                    )
                ) {
                    Text("Nazad")
                }

                Button(
                    onClick = {
                        filterVisible = !filterVisible
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ACTION_BUTTON_COLOR,
                        contentColor = Color.White
                    )
                ) {
                    Text("Filter")
                }

                Button(
                    onClick = {
                        currentPage = 0
                        sortDescending = !sortDescending
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ACTION_BUTTON_COLOR,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        if (sortDescending) {
                            "Ocena ↓"
                        } else {
                            "Ocena ↑"
                        }
                    )
                }
            }

            if (filterVisible) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        currentPage = 0
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Pretraga po naslovu") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = minRatingText,
                    onValueChange = {
                        minRatingText = it
                        currentPage = 0
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Minimalna ocena") },
                    singleLine = true
                )

                TextButton(
                    onClick = {
                        resetFilters()
                    }
                ) {
                    Text("Resetuj filtere")
                }
            }

            Text(
                text = "Ukupno filmova: ${visibleMovies.size}",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (state.error != null) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = state.error,
                    color = MaterialTheme.colorScheme.error
                )

                Button(
                    onClick = onRetry,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("Pokušaj ponovo")
                }
            }
        }

        if (state.isLoading && state.movies.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return
        }

        if (pagedMovies.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(emptyText)
            }
            return
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(end = 6.dp)
        ) {
            val isCompactWidth = maxWidth < 700.dp
            val isSmallHeight = maxHeight < 650.dp

            val cardHeight = when {
                isCompactWidth -> 142.dp
                isSmallHeight -> 124.dp
                else -> 132.dp
            }

            val imageWidth = when {
                isCompactWidth -> 96.dp
                isSmallHeight -> 145.dp
                else -> 170.dp
            }

            val imageHeight = when {
                isCompactWidth -> 92.dp
                isSmallHeight -> 92.dp
                else -> 108.dp
            }

            val descriptionLines = when {
                isCompactWidth -> 1
                isSmallHeight -> 1
                else -> 2
            }

            val listHorizontalPadding = when {
                maxWidth > 1300.dp -> 220.dp
                maxWidth > 1000.dp -> 120.dp
                maxWidth > 700.dp -> 48.dp
                else -> 16.dp
            }

            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(end = 16.dp),
                    contentPadding = PaddingValues(
                        start = listHorizontalPadding,
                        end = listHorizontalPadding,
                        bottom = 8.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(pagedMovies) { movie ->
                        MovieCollectionItem(
                            movie = movie,
                            removeText = removeText,
                            cardHeight = cardHeight,
                            imageWidth = imageWidth,
                            imageHeight = imageHeight,
                            descriptionLines = descriptionLines,
                            compact = isCompactWidth,
                            onMovieClick = {
                                onMovieClick(movie.id)
                            },
                            onRemoveClick = {
                                onRemoveClick(movie.id)
                            }
                        )
                    }
                }

                AppVerticalScrollbar(
                    listState = listState,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                )
            }
        }

        CollectionPager(
            currentPage = safePage,
            totalPages = totalPages,
            onPrevious = {
                currentPage = (safePage - 1).coerceAtLeast(0)
            },
            onNext = {
                currentPage = (safePage + 1).coerceAtMost(totalPages - 1)
            }
        )
    }
}

@Composable
private fun CollectionPager(
    currentPage: Int,
    totalPages: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onPrevious,
            enabled = currentPage > 0
        ) {
            Text("Prethodna")
        }

        Text(
            text = "Strana ${currentPage + 1}/$totalPages",
            modifier = Modifier.padding(horizontal = 20.dp),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )

        OutlinedButton(
            onClick = onNext,
            enabled = currentPage < totalPages - 1
        ) {
            Text("Sledeća")
        }
    }
}

@Composable
private fun MovieCollectionItem(
    movie: Movie,
    removeText: String,
    cardHeight: Dp,
    imageWidth: Dp,
    imageHeight: Dp,
    descriptionLines: Int,
    compact: Boolean,
    onMovieClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    val imageUrl = ImageUrlBuilder.poster(movie.posterPath)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(cardHeight)
            .clickable(onClick = onMovieClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (imageUrl.isNotBlank()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = movie.title,
                    modifier = Modifier
                        .width(imageWidth)
                        .height(imageHeight)
                        .clip(MaterialTheme.shapes.medium),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .width(imageWidth)
                        .height(imageHeight),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Nema slike")
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Ocena: ${movie.rating}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Text(
                    text = movie.description,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp),
                    maxLines = descriptionLines,
                    overflow = TextOverflow.Ellipsis
                )

                if (compact) {
                    OutlinedButton(
                        onClick = onRemoveClick,
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Text(removeText)
                    }
                }
            }

            if (!compact) {
                Spacer(modifier = Modifier.width(12.dp))

                OutlinedButton(
                    onClick = onRemoveClick
                ) {
                    Text(removeText)
                }
            }
        }
    }
}