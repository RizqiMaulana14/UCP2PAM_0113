package com.example.ternakku.uicontroller

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.R
import com.example.ternakku.uicontroller.routes.DestinasiDetail
import com.example.ternakku.uicontroller.routes.DestinasiEdit
import com.example.ternakku.uicontroller.routes.DestinasiEntry
import com.example.ternakku.uicontroller.routes.DestinasiHome
import com.example.ternakku.uicontroller.routes.DestinasiLogin
import com.example.ternakku.uicontroller.routes.DestinasiRegister
import com.example.ternakku.view.HalamanDetail
import com.example.ternakku.view.HalamanEdit
import com.example.ternakku.view.HalamanEntry
import com.example.ternakku.view.HalamanHome
import com.example.ternakku.view.HalamanLogin
import com.example.ternakku.view.HalamanRegister
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.DetailViewModel
import com.example.ternakku.viewmodel.EditViewModel
import com.example.ternakku.viewmodel.EntryViewModel
import com.example.ternakku.viewmodel.HomeViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel

@Composable
fun TernakApp(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory),
    modifier: Modifier = Modifier
) {
    val isLoggedIn by authViewModel.isLoggedIn.collectAsStateWithLifecycle()
    val username by authViewModel.username.collectAsStateWithLifecycle()

    if (isLoggedIn == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        val startDestination = remember {
            if (isLoggedIn == true) DestinasiHome.route else DestinasiLogin.route
        }

        PetaNavigasi(
            navController = navController,
            startDestination = startDestination,
            authViewModel = authViewModel,
            username = username,
            modifier = modifier
        )
    }
}

@Composable
fun PetaNavigasi(
    navController: NavHostController,
    startDestination: String,
    authViewModel: AuthViewModel,
    username: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sessionExpiredMsg = stringResource(R.string.sesi_berakhir)

    val navigateToLoginClearBackstack: () -> Unit = {
        authViewModel.logout()
        navController.navigate(DestinasiLogin.route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    val handleSessionExpired: () -> Unit = {
        Toast.makeText(
            context,
            sessionExpiredMsg,
            Toast.LENGTH_SHORT
        ).show()
        navigateToLoginClearBackstack()
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(route = DestinasiLogin.route) {
            HalamanLogin(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(route = DestinasiRegister.route) {
            HalamanRegister(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = DestinasiHome.route) {
            val homeViewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanHome(
                viewModel = homeViewModel,
                username = username,
                navigateToEntry = {
                    navController.navigate(DestinasiEntry.route)
                },
                navigateToDetail = { hewanId ->
                    navController.navigate("${DestinasiDetail.route}/$hewanId")
                },
                onLogout = navigateToLoginClearBackstack,
                onSessionExpired = handleSessionExpired
            )
        }

        composable(route = DestinasiEntry.route) {
            val entryViewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanEntry(
                viewModel = entryViewModel,
                navigateBack = { navController.popBackStack() },
                onSessionExpired = handleSessionExpired
            )
        }

        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetail.hewanIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            val detailViewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanDetail(
                viewModel = detailViewModel,
                navigateToEdit = { hewanId ->
                    navController.navigate("${DestinasiEdit.route}/$hewanId")
                },
                navigateBack = { navController.popBackStack() },
                onSessionExpired = handleSessionExpired
            )
        }

        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiEdit.hewanIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            val editViewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanEdit(
                viewModel = editViewModel,
                navigateBack = { navController.popBackStack() },
                onSessionExpired = handleSessionExpired
            )
        }
    }
}
