package com.example.rummyscore.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.rummyscore.viewmodel.GameViewModel
import com.example.rummyscore.viewmodel.GameViewModelFactory
import com.example.rummyscore.viewmodel.HomeViewModel
import com.example.rummyscore.viewmodel.HomeViewModelFactory
import com.example.rummyscore.viewmodel.NewGameViewModel
import com.example.rummyscore.viewmodel.NewGameViewModelFactory
import com.example.rummyscore.viewmodel.SettingsViewModel
import com.example.rummyscore.viewmodel.SettingsViewModelFactory

object Routes {
    const val Home = "home"
    const val NewGame = "new_game"
    const val Settings = "settings"
    const val Game = "game"
}

@Composable
fun RummyScoreApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val container = LocalAppContainer.current

    NavHost(
        navController = navController,
        startDestination = Routes.Home,
        modifier = modifier
    ) {
        composable(Routes.Home) {
            val viewModel: HomeViewModel = viewModel(
                factory = HomeViewModelFactory(container.gameRepository)
            )
            val navigationGameId by viewModel.navigationGameId.collectAsStateWithLifecycle()
            if (navigationGameId != null) {
                LaunchedEffect(navigationGameId) {
                    navController.navigate("${Routes.Game}/${navigationGameId}")
                    viewModel.onNavigationHandled()
                }
            }
            HomeScreen(
                viewModel = viewModel,
                onNewGame = { navController.navigate(Routes.NewGame) },
                onOpenGame = { gameId -> navController.navigate("${Routes.Game}/$gameId") },
                onOpenSettings = { navController.navigate(Routes.Settings) }
            )
        }
        composable(Routes.NewGame) {
            val viewModel: NewGameViewModel = viewModel(
                factory = NewGameViewModelFactory(
                    container.gameRepository,
                    container.settingsRepository
                )
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            if (uiState.createdGameId != null) {
                LaunchedEffect(uiState.createdGameId) {
                    navController.navigate("${Routes.Game}/${uiState.createdGameId}") {
                        popUpTo(Routes.Home)
                    }
                    viewModel.onNavigationHandled()
                }
            }
            NewGameScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onGameNameChange = viewModel::updateGameName,
                onOutLimitChange = viewModel::updateOutLimit,
                onPlayerNameChange = viewModel::updatePlayerName,
                onAddPlayer = viewModel::addPlayer,
                onRemovePlayer = viewModel::removePlayer,
                onStartGame = viewModel::startGame
            )
        }
        composable(
            route = "${Routes.Game}/{gameId}",
            arguments = listOf(navArgument("gameId") { type = NavType.LongType })
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments?.getLong("gameId") ?: 0L
            val viewModel = viewModel<GameViewModel>(
                factory = GameViewModelFactory(container.gameRepository, gameId)
            )
            val deleted by viewModel.gameDeleted.collectAsStateWithLifecycle()
            if (deleted) {
                LaunchedEffect(Unit) {
                    viewModel.onDeleteHandled()
                    navController.popBackStack(Routes.Home, inclusive = false)
                }
            }
            GameScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.Settings) {
            val viewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModelFactory(container.settingsRepository)
            )
            SettingsScreen(
                uiState = viewModel.uiState.collectAsStateWithLifecycle().value,
                onBack = { navController.popBackStack() },
                onOutLimitChange = viewModel::updateDefaultOutLimit,
                onSave = viewModel::save
            )
        }
    }
}
