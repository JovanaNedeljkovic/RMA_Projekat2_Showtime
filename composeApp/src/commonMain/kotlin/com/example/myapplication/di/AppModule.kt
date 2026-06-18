package com.example.myapplication.di

import com.example.myapplication.core.database.AppDatabase
import com.example.myapplication.core.database.MovieDao
import com.example.myapplication.core.database.QuizDao
import com.example.myapplication.core.database.buildAppDatabase
import com.example.myapplication.core.database.getDatabaseBuilder
import com.example.myapplication.core.datastore.TokenStorage
import com.example.myapplication.core.datastore.createTokenDataStore
import com.example.myapplication.core.session.SessionManager
import com.example.myapplication.data.remote.AuthApi
import com.example.myapplication.data.remote.HttpClientFactory
import com.example.myapplication.data.remote.LibraryApi
import com.example.myapplication.data.remote.MoviesApi
import com.example.myapplication.data.repository.AuthRepositoryImpl
import com.example.myapplication.data.repository.MoviesRepositoryImpl
import com.example.myapplication.data.repository.QuizRepositoryImpl
import com.example.myapplication.domain.repository.AuthRepository
import com.example.myapplication.domain.repository.MoviesRepository
import com.example.myapplication.domain.repository.QuizRepository
import com.example.myapplication.presentation.auth.AuthViewModel
import com.example.myapplication.presentation.library.FavoritesViewModel
import com.example.myapplication.presentation.library.WatchlistViewModel
import com.example.myapplication.presentation.movies.MovieDetailsViewModel
import com.example.myapplication.presentation.movies.MoviesViewModel
import com.example.myapplication.presentation.profile.ProfileViewModel
import com.example.myapplication.presentation.quiz.QuizViewModel
import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    single<TokenStorage> {
        TokenStorage(
            dataStore = createTokenDataStore()
        )
    }

    single<SessionManager> {
        SessionManager(
            tokenStorage = get<TokenStorage>()
        )
    }

    single<HttpClient> {
        HttpClientFactory.create(
            sessionManager = get<SessionManager>()
        )
    }

    single<Ktorfit> {
        Ktorfit.Builder()
            .httpClient(get<HttpClient>())
            .baseUrl("https://rma.finlab.rs/")
            .build()
    }

    single<MoviesApi> {
        get<Ktorfit>().create<MoviesApi>()
    }

    single<AuthApi> {
        get<Ktorfit>().create<AuthApi>()
    }

    single<LibraryApi> {
        get<Ktorfit>().create<LibraryApi>()
    }

    single<AppDatabase> {
        buildAppDatabase(
            builder = getDatabaseBuilder()
        )
    }

    single<MovieDao> {
        get<AppDatabase>().movieDao()
    }

    single<QuizDao> {
        get<AppDatabase>().quizDao()
    }

    single<AuthRepository> {
        AuthRepositoryImpl(
            authApi = get<AuthApi>(),
            tokenStorage = get<TokenStorage>()
        )
    }

    single<MoviesRepository> {
        MoviesRepositoryImpl(
            api = get<MoviesApi>(),
            libraryApi = get<LibraryApi>(),
            movieDao = get<MovieDao>(),
            tokenStorage = get<TokenStorage>()
        )
    }

    single<QuizRepository> {
        QuizRepositoryImpl(
            movieDao = get<MovieDao>(),
            quizDao = get<QuizDao>(),
            moviesApi = get<MoviesApi>()
        )
    }

    viewModel<AuthViewModel> {
        AuthViewModel(
            authRepository = get<AuthRepository>()
        )
    }

    viewModel<MoviesViewModel> {
        MoviesViewModel(
            repository = get<MoviesRepository>()
        )
    }

    viewModel<MovieDetailsViewModel> { parameters ->
        MovieDetailsViewModel(
            movieId = parameters.get(),
            repository = get<MoviesRepository>()
        )
    }

    viewModel<ProfileViewModel> {
        ProfileViewModel(
            authRepository = get<AuthRepository>(),
            moviesRepository = get<MoviesRepository>(),
            quizRepository = get<QuizRepository>()
        )
    }

    viewModel<FavoritesViewModel> {
        FavoritesViewModel(
            repository = get<MoviesRepository>()
        )
    }

    viewModel<WatchlistViewModel> {
        WatchlistViewModel(
            repository = get<MoviesRepository>()
        )
    }

    viewModel<QuizViewModel> {
        QuizViewModel(
            quizRepository = get<QuizRepository>()
        )
    }
}