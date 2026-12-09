package com.example.ucp2.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2.TernakKuApplication
import com.example.ucp2.core.datastore.UserSession
import com.example.ucp2.feature.auth.ui.AuthViewModel
import com.example.ucp2.feature.auth.ui.LoginScreen
import com.example.ucp2.feature.auth.ui.RegisterScreen
import com.example.ucp2.feature.hewan.ui.HewanDetailScreen
import com.example.ucp2.feature.hewan.ui.HewanFormScreen
import com.example.ucp2.feature.hewan.ui.HewanFormViewModel
import com.example.ucp2.feature.hewan.ui.HewanListViewModel
import com.example.ucp2.feature.hewan.ui.HomeScreen
import com.example.ucp2.ui.theme.ForestGreen
import kotlinx.coroutines.flow.first

/**
 * Definisi rute Navigation Compose pada aplikasi TernakKU.
 */
object TernakKuRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val DETAIL = "hewan_detail/{hewanId}"
    const val FORM_ADD = "hewan_form"
    const val FORM_EDIT = "hewan_form?hewanId={hewanId}"

    fun detailRoute(hewanId: Int) = "hewan_detail/$hewanId"
    fun editRoute(hewanId: Int) = "hewan_form?hewanId=$hewanId"
}

/**
 * Grafik navigasi utama Single-Activity TernakKU.
 * Melakukan pengecekan token JWT otomatis saat aplikasi dibuka serta mendengarkan
 * event 401/403 dari [UnauthorizedEventBus] untuk memaksa logout ke halaman Login.
 */
@Composable
fun TernakKuNavGraph(app: TernakKuApplication) {
    val navController = rememberNavController()
    val session by app.sessionDataStore.sessionFlow.collectAsStateWithLifecycle(
        initialValue = UserSession()
    )

    var startDestination by remember { mutableStateOf<String?>(null) }
    var loginBannerMessage by remember { mutableStateOf<String?>(null) }

    // Layer keamanan 1: Cek token JWT di DataStore saat aplikasi pertama kali dibuka
    LaunchedEffect(Unit) {
        val initialSession = app.sessionDataStore.sessionFlow.first()
        startDestination = if (initialSession.isLoggedIn) {
            TernakKuRoutes.HOME
        } else {
            TernakKuRoutes.LOGIN
        }
    }

    // Layer keamanan 2: Paksa logout ke Login apabila interceptor menerima HTTP 401/403
    LaunchedEffect(Unit) {
        app.unauthorizedEventBus.events.collect { message ->
            loginBannerMessage = message
            navController.navigate(TernakKuRoutes.LOGIN) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val resolvedStart = startDestination
    if (resolvedStart == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = ForestGreen)
        }
        return
    }

    NavHost(
        navController = navController,
        startDestination = resolvedStart
    ) {
        composable(TernakKuRoutes.LOGIN) {
            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModel.provideFactory(app.authRepository)
            )
            LoginScreen(
                viewModel = authViewModel,
                initialBannerMessage = loginBannerMessage,
                onLoginSuccess = {
                    loginBannerMessage = null
                    navController.navigate(TernakKuRoutes.HOME) {
                        popUpTo(TernakKuRoutes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    loginBannerMessage = null
                    navController.navigate(TernakKuRoutes.REGISTER)
                }
            )
        }

        composable(TernakKuRoutes.REGISTER) {
            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModel.provideFactory(app.authRepository)
            )
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = { message ->
                    loginBannerMessage = message
                    navController.popBackStack()
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(TernakKuRoutes.HOME) {
            val listViewModel: HewanListViewModel = viewModel(
                factory = HewanListViewModel.provideFactory(
                    hewanRepository = app.hewanRepository,
                    sessionDataStore = app.sessionDataStore
                )
            )

            // Muat ulang katalog ketika kembali dari layar Detail atau Form
            val savedStateHandle = it.savedStateHandle
            val shouldRefresh by savedStateHandle
                .getStateFlow("refresh_hewan", false)
                .collectAsStateWithLifecycle()

            LaunchedEffect(shouldRefresh) {
                if (shouldRefresh) {
                    listViewModel.loadHewan()
                    savedStateHandle["refresh_hewan"] = false
                }
            }

            HomeScreen(
                username = session.username,
                viewModel = listViewModel,
                onHewanClick = { id ->
                    navController.navigate(TernakKuRoutes.detailRoute(id))
                },
                onAddHewanClick = {
                    navController.navigate(TernakKuRoutes.FORM_ADD)
                },
                onLogoutSuccess = {
                    loginBannerMessage = null
                    navController.navigate(TernakKuRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = TernakKuRoutes.DETAIL,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            val detailViewModel: HewanFormViewModel = viewModel(
                factory = HewanFormViewModel.provideFactory(app.hewanRepository)
            )

            // Muat ulang detail bila kembali dari mode edit
            val savedStateHandle = backStackEntry.savedStateHandle
            val shouldRefreshDetail by savedStateHandle
                .getStateFlow("refresh_detail", false)
                .collectAsStateWithLifecycle()

            LaunchedEffect(shouldRefreshDetail) {
                if (shouldRefreshDetail) {
                    detailViewModel.loadDetail(hewanId)
                    savedStateHandle["refresh_detail"] = false
                }
            }

            HewanDetailScreen(
                hewanId = hewanId,
                viewModel = detailViewModel,
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { id ->
                    navController.navigate(TernakKuRoutes.editRoute(id))
                },
                onDeletedSuccess = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("refresh_hewan", true)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = TernakKuRoutes.FORM_EDIT,
            arguments = listOf(
                navArgument("hewanId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val rawId = backStackEntry.arguments?.getInt("hewanId") ?: -1
            val editingId = rawId.takeIf { it > 0 }
            val formViewModel: HewanFormViewModel = viewModel(
                factory = HewanFormViewModel.provideFactory(app.hewanRepository)
            )

            HewanFormScreen(
                editingId = editingId,
                viewModel = formViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSavedSuccess = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("refresh_detail", true)
                    navController.getBackStackEntry(TernakKuRoutes.HOME)
                        .savedStateHandle["refresh_hewan"] = true
                    navController.popBackStack()
                }
            )
        }
    }
}
