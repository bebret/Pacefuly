package com.example.pacefuly.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pacefuly.core.designsystem.PurpleBackground
import com.example.pacefuly.core.designsystem.SurfaceBackground
import com.example.pacefuly.core.designsystem.ThemeStore
import com.example.pacefuly.core.session.SessionStore
import com.example.pacefuly.feature.auth.LoginScreen
import com.example.pacefuly.feature.auth.RegisterScreen
import com.example.pacefuly.feature.companion.CompanionScreen
import com.example.pacefuly.feature.companion.data.CompanionStore
import com.example.pacefuly.feature.companion.data.CustomAvatarStore
import com.example.pacefuly.feature.empathy.EmpathyScreen
import com.example.pacefuly.feature.focus.FocusScreen
import com.example.pacefuly.feature.focus.FocusShortcut
import com.example.pacefuly.feature.home.HomeScreen
import com.example.pacefuly.feature.profile.ProfileScreen
import com.example.pacefuly.feature.splash.SplashScreen
import com.example.pacefuly.feature.taskbreaker.TaskBreakerScreen
import com.example.pacefuly.feature.taskbreaker.data.TaskPlanStore
import com.example.pacefuly.feature.vault.RewardDialog
import com.example.pacefuly.feature.vault.VaultScreen
import com.example.pacefuly.feature.vault.WelcomeBackDialog
import com.example.pacefuly.feature.vault.data.RewardResult
import com.example.pacefuly.feature.vault.data.VaultStore

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val TASK_BREAKER = "taskbreaker?resume={resume}"

    fun taskBreakerRoute(resume: Boolean = false): String = "taskbreaker?resume=$resume"
    const val VAULT = "vault"
    const val COMPANION = "companion"
}

@Composable
fun PacefulyApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.Home) }
    val startDestination = remember {
        if (SessionStore.isSignedIn()) Routes.HOME else Routes.SPLASH
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier.fillMaxSize(),
        enterTransition = pacefulyEnterTransition,
        exitTransition = pacefulyExitTransition,
        popEnterTransition = pacefulyPopEnterTransition,
        popExitTransition = pacefulyPopExitTransition,
    ) {
        composable(Routes.SPLASH) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(PurpleBackground),
            ) {
                SplashScreen(
                    onSignIn = { navController.navigate(Routes.LOGIN) },
                    onSignUp = { navController.navigate(Routes.REGISTER) },
                )
            }
        }

        composable(Routes.LOGIN) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(SurfaceBackground),
            ) {
                LoginScreen(
                    onBack = { navController.popBackStack() },
                    onOpenRegister = { navController.navigate(Routes.REGISTER) },
                    onSignedIn = {
                        SessionStore.signIn()
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    },
                )
            }
        }

        composable(Routes.REGISTER) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(SurfaceBackground),
            ) {
                RegisterScreen(
                    onBack = { navController.popBackStack() },
                    onOpenLogin = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.REGISTER) { inclusive = true }
                        }
                    },
                    onRegistered = { displayName ->
                        SessionStore.signIn(displayName)
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    },
                )
            }
        }

        composable(Routes.HOME) {
            var welcomeReward by remember { mutableStateOf<RewardResult?>(null) }
            val welcomeOffer by VaultStore.welcomeBack.collectAsStateWithLifecycle()

            Scaffold(
                containerColor = PurpleBackground,
                bottomBar = {
                    PacefulyBottomBar(
                        selected = selectedTab,
                        onSelect = { selectedTab = it },
                    )
                },
            ) { innerPadding ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding()),
                ) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            fadeIn(tween(260, easing = FastOutSlowInEasing)) togetherWith
                                fadeOut(tween(180, easing = FastOutSlowInEasing))
                        },
                        label = "tab",
                    ) { tab ->
                        when (tab) {
                            HomeTab.Home -> HomeScreen(
                                onStartTask = {
                                    navController.navigate(Routes.taskBreakerRoute(resume = false))
                                },
                                onResumeTask = {
                                    navController.navigate(Routes.taskBreakerRoute(resume = true))
                                },
                                onOpenVault = { navController.navigate(Routes.VAULT) },
                                onOpenCompanion = { navController.navigate(Routes.COMPANION) },
                            )

                            HomeTab.FocusRoom -> FocusScreen()

                            HomeTab.EmpathyAi -> EmpathyScreen(
                                onStartBreak = {
                                    FocusShortcut.requestBreak(5)
                                    selectedTab = HomeTab.FocusRoom
                                },
                                onBreakTask = {
                                    navController.navigate(Routes.taskBreakerRoute(resume = false))
                                },
                            )

                            HomeTab.Profile -> {
                                val darkMode by ThemeStore.isDarkMode.collectAsStateWithLifecycle()
                                ProfileScreen(
                                    displayName = SessionStore.displayName().orEmpty(),
                                    darkMode = darkMode,
                                    onToggleDarkMode = ThemeStore::toggle,
                                    onSignOut = {
                                        SessionStore.signOut()
                                        selectedTab = HomeTab.Home
                                        navController.navigate(Routes.SPLASH) {
                                            popUpTo(Routes.HOME) { inclusive = true }
                                        }
                                    },
                                    onDeleteAccount = {
                                        VaultStore.clear()
                                        CompanionStore.clear()
                                        CustomAvatarStore.clear()
                                        TaskPlanStore.clear()
                                        SessionStore.signOut()
                                        selectedTab = HomeTab.Home
                                        navController.navigate(Routes.SPLASH) {
                                            popUpTo(Routes.HOME) { inclusive = true }
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }

            welcomeOffer?.let { offer ->
                WelcomeBackDialog(
                    offer = offer,
                    onClaim = { welcomeReward = VaultStore.claimWelcomeGift() },
                    onLater = { VaultStore.dismissWelcomeBack() },
                )
            }

            welcomeReward?.let { reward ->
                RewardDialog(
                    result = reward,
                    onDismiss = { welcomeReward = null },
                )
            }
        }

        composable(
            route = Routes.TASK_BREAKER,
            arguments = listOf(
                navArgument("resume") {
                    type = NavType.BoolType
                    defaultValue = false
                },
            ),
        ) { entry ->
            TaskBreakerScreen(
                onExit = { navController.popBackStack() },
                resume = entry.arguments?.getBoolean("resume") ?: false,
            )
        }

        composable(Routes.VAULT) {
            VaultScreen(
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.COMPANION) {
            CompanionScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
