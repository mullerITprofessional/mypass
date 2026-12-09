package com.privatevault.app.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.privatevault.app.di.ServiceLocator
import com.privatevault.app.domain.model.VaultState
import com.privatevault.app.presentation.components.PremiumBottomNavigation
import com.privatevault.app.presentation.screens.categories.CategoryManagementScreen
import com.privatevault.app.presentation.screens.categories.CategoryManagementViewModel
import com.privatevault.app.presentation.screens.dashboard.DashboardScreen
import com.privatevault.app.presentation.screens.dashboard.DashboardViewModel
import com.privatevault.app.presentation.screens.detail.CredentialDetailScreen
import com.privatevault.app.presentation.screens.detail.CredentialDetailViewModel
import com.privatevault.app.presentation.screens.edit.AddEditCredentialScreen
import com.privatevault.app.presentation.screens.edit.AddEditCredentialViewModel
import com.privatevault.app.presentation.screens.settings.SettingsScreen
import com.privatevault.app.presentation.screens.settings.SettingsViewModel
import com.privatevault.app.presentation.screens.setup.SetupScreen
import com.privatevault.app.presentation.screens.setup.SetupViewModel
import com.privatevault.app.presentation.screens.splash.SplashScreen
import com.privatevault.app.presentation.screens.unlock.UnlockScreen
import com.privatevault.app.presentation.screens.unlock.UnlockViewModel
import com.privatevault.app.presentation.screens.vault.AllCredentialsScreen
import com.privatevault.app.presentation.screens.vault.AllCredentialsViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val vaultState by ServiceLocator.sessionManager.vaultState.collectAsState()

    // Auto-route to Unlock screen whenever the vault is locked
    LaunchedEffect(vaultState) {
        if (vaultState is VaultState.Locked) {
            val destination = navController.currentDestination?.route
            if (destination != Screen.Unlock.route && destination != Screen.Splash.route && destination != Screen.Setup.route) {
                navController.navigate(Screen.Unlock.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    val showBottomBar = currentRoute in listOf(
        Screen.Dashboard.route,
        Screen.Vault.route,
        "vault",
        Screen.Favorites.route,
        Screen.Settings.route
    )

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (showBottomBar) {
                val selectedTab = when {
                    currentRoute?.startsWith("dashboard") == true -> "dashboard"
                    currentRoute?.startsWith("vault") == true -> "vault"
                    currentRoute?.startsWith("favorites") == true -> "favorites"
                    currentRoute?.startsWith("settings") == true -> "settings"
                    else -> "dashboard"
                }
                PremiumBottomNavigation(
                    currentRoute = selectedTab,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.Dashboard.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            // Splash
            composable(Screen.Splash.route) {
                SplashScreen(
                    onNavigateToSetup = {
                        navController.navigate(Screen.Setup.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    },
                    onNavigateToUnlock = {
                        navController.navigate(Screen.Unlock.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            // Setup
            composable(Screen.Setup.route) {
                val setupViewModel = remember {
                    SetupViewModel(
                        ServiceLocator.setupMasterPasswordUseCase,
                        ServiceLocator.evaluatePasswordStrengthUseCase,
                        ServiceLocator.biometricAuthUseCase,
                        ServiceLocator.biometricHelper.isBiometricHardwareAvailable()
                    )
                }
                SetupScreen(
                    viewModel = setupViewModel,
                    onSetupComplete = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Setup.route) { inclusive = true }
                        }
                    }
                )
            }

            // Unlock
            composable(Screen.Unlock.route) {
                val unlockViewModel = remember {
                    UnlockViewModel(
                        ServiceLocator.unlockVaultUseCase,
                        ServiceLocator.biometricAuthUseCase
                    )
                }
                UnlockScreen(
                    viewModel = unlockViewModel,
                    onUnlockSuccess = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Unlock.route) { inclusive = true }
                        }
                    }
                )
            }

            // Dashboard
            composable(Screen.Dashboard.route) {
                val dashboardViewModel = remember {
                    DashboardViewModel(
                        ServiceLocator.credentialRepository,
                        ServiceLocator.categoryRepository,
                        ServiceLocator.toggleFavoriteUseCase,
                        ServiceLocator.sessionManager
                    )
                }
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    onNavigateToAddCredential = { catId ->
                        navController.navigate(Screen.AddCredential.createRoute(catId))
                    },
                    onNavigateToCredentialDetail = { id ->
                        navController.navigate(Screen.CredentialDetail.createRoute(id))
                    },
                    onNavigateToCategory = { catId ->
                        navController.navigate(Screen.Vault.createRoute(catId))
                    },
                    onNavigateToVault = {
                        navController.navigate(Screen.Vault.createRoute(null))
                    },
                    onNavigateToFavorites = {
                        navController.navigate(Screen.Favorites.route)
                    },
                    onNavigateToCategoriesManage = {
                        navController.navigate(Screen.CategoryManagement.route)
                    },
                    onNavigateToSettings = {
                        navController.navigate(Screen.Settings.route)
                    }
                )
            }

            // Vault (All Credentials)
            composable(
                route = Screen.Vault.route,
                arguments = listOf(
                    navArgument("category") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val categoryParam = backStackEntry.arguments?.getString("category")
                val vaultViewModel = remember(categoryParam) {
                    AllCredentialsViewModel(
                        ServiceLocator.getCredentialsUseCase,
                        ServiceLocator.categoryRepository,
                        ServiceLocator.toggleFavoriteUseCase,
                        initialCategoryId = categoryParam,
                        initialOnlyFavorites = false
                    )
                }
                AllCredentialsScreen(
                    viewModel = vaultViewModel,
                    screenTitle = "Vault",
                    onNavigateToAddCredential = { catId ->
                        navController.navigate(Screen.AddCredential.createRoute(catId))
                    },
                    onNavigateToCredentialDetail = { id ->
                        navController.navigate(Screen.CredentialDetail.createRoute(id))
                    }
                )
            }

            // Favorites
            composable(Screen.Favorites.route) {
                val favViewModel = remember {
                    AllCredentialsViewModel(
                        ServiceLocator.getCredentialsUseCase,
                        ServiceLocator.categoryRepository,
                        ServiceLocator.toggleFavoriteUseCase,
                        initialCategoryId = null,
                        initialOnlyFavorites = true
                    )
                }
                AllCredentialsScreen(
                    viewModel = favViewModel,
                    screenTitle = "Favorites",
                    onNavigateToAddCredential = { catId ->
                        navController.navigate(Screen.AddCredential.createRoute(catId))
                    },
                    onNavigateToCredentialDetail = { id ->
                        navController.navigate(Screen.CredentialDetail.createRoute(id))
                    }
                )
            }

            // Settings
            composable(Screen.Settings.route) {
                val settingsViewModel = remember {
                    SettingsViewModel(
                        ServiceLocator.securityPrefs,
                        ServiceLocator.changeMasterPasswordUseCase,
                        ServiceLocator.evaluatePasswordStrengthUseCase,
                        ServiceLocator.biometricAuthUseCase,
                        ServiceLocator.sessionManager,
                        ServiceLocator.biometricHelper.isBiometricHardwareAvailable()
                    )
                }
                SettingsScreen(
                    viewModel = settingsViewModel,
                    onLockVault = {
                        navController.navigate(Screen.Unlock.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            // Add Credential
            composable(
                route = Screen.AddCredential.route,
                arguments = listOf(
                    navArgument("category") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val categoryParam = backStackEntry.arguments?.getString("category")
                val addViewModel = remember(categoryParam) {
                    AddEditCredentialViewModel(
                        ServiceLocator.saveCredentialUseCase,
                        ServiceLocator.getCredentialByIdUseCase,
                        ServiceLocator.categoryRepository,
                        credentialIdToEdit = null,
                        preselectedCategoryId = categoryParam
                    )
                }
                AddEditCredentialScreen(
                    viewModel = addViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // Edit Credential
            composable(
                route = Screen.EditCredential.route,
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                val editViewModel = remember(id) {
                    AddEditCredentialViewModel(
                        ServiceLocator.saveCredentialUseCase,
                        ServiceLocator.getCredentialByIdUseCase,
                        ServiceLocator.categoryRepository,
                        credentialIdToEdit = id,
                        preselectedCategoryId = null
                    )
                }
                AddEditCredentialScreen(
                    viewModel = editViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // Credential Detail
            composable(
                route = Screen.CredentialDetail.route,
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                val detailViewModel = remember(id) {
                    CredentialDetailViewModel(
                        ServiceLocator.getCredentialByIdUseCase,
                        ServiceLocator.deleteCredentialUseCase,
                        ServiceLocator.toggleFavoriteUseCase,
                        ServiceLocator.sessionManager,
                        credentialId = id
                    )
                }
                CredentialDetailScreen(
                    viewModel = detailViewModel,
                    onNavigateToEdit = { editId ->
                        navController.navigate(Screen.EditCredential.createRoute(editId))
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // Category Management
            composable(Screen.CategoryManagement.route) {
                val catViewModel = remember {
                    CategoryManagementViewModel(
                        ServiceLocator.getCategoriesUseCase,
                        ServiceLocator.saveCategoryUseCase,
                        ServiceLocator.deleteCategoryUseCase
                    )
                }
                CategoryManagementScreen(
                    viewModel = catViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
