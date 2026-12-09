package com.privatevault.app.presentation.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.privatevault.app.domain.model.Category
import com.privatevault.app.domain.model.Credential
import com.privatevault.app.domain.repository.CategoryRepository
import com.privatevault.app.domain.repository.CredentialRepository
import com.privatevault.app.domain.usecase.credential.ToggleFavoriteUseCase
import com.privatevault.app.security.VaultSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class DashboardUiState(
    val totalCredentials: Int = 0,
    val totalCategories: Int = 0,
    val totalFavorites: Int = 0,
    val categories: List<Category> = emptyList(),
    val recentlyAdded: List<Credential> = emptyList(),
    val searchQuery: String = ""
)

class DashboardViewModel(
    private val credentialRepository: CredentialRepository,
    private val categoryRepository: CategoryRepository,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val sessionManager: VaultSessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            combine(
                credentialRepository.getTotalCount(),
                categoryRepository.getCategoryCount(),
                credentialRepository.getFavoritesCount(),
                categoryRepository.getAllCategories(),
                credentialRepository.getRecentlyAdded(limit = 5)
            ) { totalCreds, totalCats, totalFavs, cats, recent ->
                DashboardUiState(
                    totalCredentials = totalCreds,
                    totalCategories = totalCats,
                    totalFavorites = totalFavs,
                    categories = cats,
                    recentlyAdded = recent
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun toggleFavorite(credentialId: String, currentFavorite: Boolean) {
        viewModelScope.launch {
            toggleFavoriteUseCase(credentialId, !currentFavorite)
        }
    }

    fun lockVault() {
        sessionManager.lock()
    }
}
