package com.example.myapplication.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.savedstate.read
import com.example.myapplication.core.session.SessionManager
import com.example.myapplication.presentation.auth.AuthLandingScreen
import com.example.myapplication.presentation.auth.LoginScreen
import com.example.myapplication.presentation.auth.SignupScreen
import com.example.myapplication.presentation.library.FavoritesScreen
import com.example.myapplication.presentation.library.WatchlistScreen
import com.example.myapplication.presentation.movies.MovieDetailsScreen
import com.example.myapplication.presentation.movies.MoviesScreen
import com.example.myapplication.presentation.profile.ProfileScreen
import com.example.myapplication.presentation.quiz.QuizScreen
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.koinInject

object Routes {
    const val AUTH_LANDING = "auth_landing"
    const val LOGIN = "login"
    const val SIGNUP = "signup"

    const val MOVIES = "movies"
    const val MOVIE_DETAILS = "movie_details"
    const val PROFILE = "profile"
    const val FAVORITES = "favorites"
    const val WATCHLIST = "watchlist"
    const val QUIZ = "quiz"

    fun movieDetails(movieId: String): String {
        return "$MOVIE_DETAILS/$movieId"
    }
}

@Composable
fun NavGraph(
    sessionManager: SessionManager = koinInject()
) {
    val navController = rememberNavController()

    LaunchedEffect(Unit) {
        sessionManager.sessionExpired.collectLatest {
            navController.navigateAndClear(Routes.AUTH_LANDING)
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.AUTH_LANDING
    ) {
        composable(Routes.AUTH_LANDING) {
            AuthLandingScreen(
                onLoginClick = {
                    navController.navigate(Routes.LOGIN)
                },
                onSignupClick = {
                    navController.navigate(Routes.SIGNUP)
                },
                onAuthenticated = {
                    navController.navigateAndClear(Routes.MOVIES)
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onSuccess = {
                    navController.navigateAndClear(Routes.MOVIES)
                },
                onSignupClick = {
                    navController.navigate(Routes.SIGNUP)
                }
            )
        }

        composable(Routes.SIGNUP) {
            SignupScreen(
                onSuccess = {
                    navController.navigateAndClear(Routes.MOVIES)
                },
                onLoginClick = {
                    navController.navigate(Routes.LOGIN)
                }
            )
        }

        composable(Routes.MOVIES) {
            MoviesScreen(
                onMovieClick = { movieId ->
                    navController.navigate(Routes.movieDetails(movieId))
                },
                onOpenProfile = {
                    navController.navigateTop(Routes.PROFILE)
                },
                onOpenFavorites = {
                    navController.navigateTop(Routes.FAVORITES)
                },
                onOpenWatchlist = {
                    navController.navigateTop(Routes.WATCHLIST)
                },
                onOpenQuiz = {
                    navController.navigate(Routes.QUIZ)
                }
            )
        }

        composable(
            route = "${Routes.MOVIE_DETAILS}/{movieId}",
            arguments = listOf(
                navArgument("movieId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val movieId = backStackEntry.arguments
                ?.read {
                    getString("movieId")
                }
                .orEmpty()

            MovieDetailsScreen(
                movieId = movieId,
                onBack = {
                    navController.popBackStack()
                },
                onHome = {
                    navController.navigateTop(Routes.MOVIES)
                },
                onOpenFavorites = {
                    navController.navigateTop(Routes.FAVORITES)
                },
                onOpenWatchlist = {
                    navController.navigateTop(Routes.WATCHLIST)
                },
                onOpenProfile = {
                    navController.navigateTop(Routes.PROFILE)
                }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack = {
                    navController.popBackStack()
                },
                onHome = {
                    navController.navigateTop(Routes.MOVIES)
                },
                onOpenFavorites = {
                    navController.navigateTop(Routes.FAVORITES)
                },
                onOpenWatchlist = {
                    navController.navigateTop(Routes.WATCHLIST)
                },
                onLoggedOut = {
                    navController.navigateAndClear(Routes.AUTH_LANDING)
                }
            )
        }

        composable(Routes.FAVORITES) {
            FavoritesScreen(
                onBack = {
                    navController.popBackStack()
                },
                onHome = {
                    navController.navigateTop(Routes.MOVIES)
                },
                onOpenWatchlist = {
                    navController.navigateTop(Routes.WATCHLIST)
                },
                onOpenProfile = {
                    navController.navigateTop(Routes.PROFILE)
                },
                onMovieClick = { movieId ->
                    navController.navigate(Routes.movieDetails(movieId))
                }
            )
        }

        composable(Routes.WATCHLIST) {
            WatchlistScreen(
                onBack = {
                    navController.popBackStack()
                },
                onHome = {
                    navController.navigateTop(Routes.MOVIES)
                },
                onOpenFavorites = {
                    navController.navigateTop(Routes.FAVORITES)
                },
                onOpenProfile = {
                    navController.navigateTop(Routes.PROFILE)
                },
                onMovieClick = { movieId ->
                    navController.navigate(Routes.movieDetails(movieId))
                }
            )
        }

        composable(Routes.QUIZ) {
            QuizScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

private fun NavHostController.navigateTop(route: String) {
    navigate(route) {
        launchSingleTop = true
    }
}

private fun NavHostController.navigateAndClear(
    route: String,
    builder: NavOptionsBuilder.() -> Unit = {}
) {
    navigate(route) {
        popUpTo(0) {
            inclusive = true
        }
        launchSingleTop = true
        builder()
    }
}