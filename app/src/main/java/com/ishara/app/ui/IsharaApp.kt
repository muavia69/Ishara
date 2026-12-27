package com.ishara.app.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ishara.app.data.IsharaSettings
import com.ishara.app.data.SettingsRepository
import com.ishara.app.service.IsharaService
import com.ishara.app.ui.screens.BackTapSettingsScreen
import com.ishara.app.ui.screens.ChargeAlertSettingsScreen
import com.ishara.app.ui.screens.FlipSettingsScreen
import com.ishara.app.ui.screens.HomeScreen
import com.ishara.app.ui.screens.SideDeckSettingsScreen
import com.ishara.app.ui.screens.TestModeScreen
import com.ishara.app.ui.screens.VolumeButtonSettingsScreen
import com.ishara.app.ui.theme.IsharaColors
import kotlinx.coroutines.launch

private object Routes {
    const val HOME = "home"
    const val BACK_TAP = "back_tap"
    const val VOLUME = "volume_buttons"
    const val FLIP = "flip_shhh"
    const val CHARGE = "charge_alert"
    const val SIDE_DECK = "side_deck"
    const val TEST_MODE = "test_mode"
}

@Composable
fun IsharaApp() {
    val context = LocalContext.current
    val repository = remember { SettingsRepository(context.applicationContext) }
    val settings by repository.settingsFlow.collectAsState(initial = IsharaSettings())
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = Modifier
            .fillMaxSize()
            .background(IsharaColors.Background)
            .safeDrawingPadding(),
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(220)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(220)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(220)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(220)
            )
        }
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                settings = settings,
                onToggleMaster = { enabled ->
                    scope.launch {
                        repository.setMasterEnabled(enabled)
                        if (enabled) {
                            IsharaService.start(context.applicationContext)
                        } else {
                            IsharaService.stop(context.applicationContext)
                        }
                    }
                },
                onToggleBackTap = { scope.launch { repository.setBackTapEnabled(it) } },
                onToggleVolume = { scope.launch { repository.setVolumeGesturesEnabled(it) } },
                onToggleFlip = { scope.launch { repository.setFlipToShhhEnabled(it) } },
                onToggleCharge = { scope.launch { repository.setChargeAlertEnabled(it) } },
                onToggleSideDeck = { scope.launch { repository.setSideDeckEnabled(it) } },
                onOpenBackTap = { navController.navigate(Routes.BACK_TAP) },
                onOpenVolume = { navController.navigate(Routes.VOLUME) },
                onOpenFlip = { navController.navigate(Routes.FLIP) },
                onOpenCharge = { navController.navigate(Routes.CHARGE) },
                onOpenSideDeck = { navController.navigate(Routes.SIDE_DECK) },
                onOpenTestMode = { navController.navigate(Routes.TEST_MODE) }
            )
        }

        composable(Routes.BACK_TAP) {
            BackTapSettingsScreen(
                settings = settings,
                onBack = { navController.popBackStack() },
                onToggleEnabled = { scope.launch { repository.setBackTapEnabled(it) } },
                onSensitivityChange = { scope.launch { repository.setBackTapSensitivity(it) } },
                onDoubleActionChange = { action, pkg ->
                    scope.launch { repository.setBackDoubleTap(action, pkg) }
                },
                onTripleActionChange = { action, pkg ->
                    scope.launch { repository.setBackTripleTap(action, pkg) }
                },
                onOpenTestMode = { navController.navigate(Routes.TEST_MODE) }
            )
        }

        composable(Routes.VOLUME) {
            VolumeButtonSettingsScreen(
                settings = settings,
                onBack = { navController.popBackStack() },
                onToggleEnabled = { scope.launch { repository.setVolumeGesturesEnabled(it) } },
                onUpdateUpDouble = { action, pkg ->
                    scope.launch { repository.setVolUpDouble(action, pkg) }
                },
                onUpdateDownDouble = { action, pkg ->
                    scope.launch { repository.setVolDownDouble(action, pkg) }
                },
                onUpdateUpLong = { action, pkg ->
                    scope.launch { repository.setVolUpLong(action, pkg) }
                },
                onUpdateDownLong = { action, pkg ->
                    scope.launch { repository.setVolDownLong(action, pkg) }
                }
            )
        }

        composable(Routes.FLIP) {
            FlipSettingsScreen(
                settings = settings,
                onBack = { navController.popBackStack() },
                onToggleEnabled = { scope.launch { repository.setFlipToShhhEnabled(it) } },
                onModeChange = { scope.launch { repository.setFlipMode(it) } }
            )
        }

        composable(Routes.CHARGE) {
            ChargeAlertSettingsScreen(
                settings = settings,
                onBack = { navController.popBackStack() },
                onToggleEnabled = { scope.launch { repository.setChargeAlertEnabled(it) } },
                onTargetLevelChange = { scope.launch { repository.setChargeTargetLevel(it) } },
                onSoundChange = { scope.launch { repository.setChargeSound(it) } }
            )
        }

        composable(Routes.SIDE_DECK) {
            SideDeckSettingsScreen(
                settings = settings,
                onBack = { navController.popBackStack() },
                onToggleEnabled = { scope.launch { repository.setSideDeckEnabled(it) } },
                onEdgeChange = { scope.launch { repository.setSideDeckEdge(it) } },
                onWidthChange = { scope.launch { repository.setSideDeckWidthDp(it) } },
                onSensitivityChange = { scope.launch { repository.setSideDeckSensitivity(it) } },
                onAppsChange = { scope.launch { repository.setSideDeckApps(it) } }
            )
        }

        composable(Routes.TEST_MODE) {
            TestModeScreen(
                settings = settings,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
