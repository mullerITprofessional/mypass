package com.privatevault.app.presentation.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Setup : Screen("setup")
    data object Unlock : Screen("unlock")
    data object Dashboard : Screen("dashboard")
    data object Vault : Screen("vault?category={category}") {
        fun createRoute(category: String? = null): String {
            return if (category != null) "vault?category=$category" else "vault"
        }
    }
    data object Favorites : Screen("favorites")
    data object Settings : Screen("settings")
    data object AddCredential : Screen("credential/add?category={category}") {
        fun createRoute(category: String? = null): String {
            return if (category != null) "credential/add?category=$category" else "credential/add"
        }
    }
    data object EditCredential : Screen("credential/edit/{id}") {
        fun createRoute(id: String) = "credential/edit/$id"
    }
    data object CredentialDetail : Screen("credential/detail/{id}") {
        fun createRoute(id: String) = "credential/detail/$id"
    }
    data object PasswordGenerator : Screen("password_generator")
    data object CategoryManagement : Screen("categories")
}
