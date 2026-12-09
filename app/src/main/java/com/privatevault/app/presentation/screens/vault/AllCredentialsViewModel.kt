package com.privatevault.app.presentation.screens.vault

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.privatevault.app.domain.model.Category
import com.privatevault.app.domain.model.Credential
import com.privatevault.app.domain.model.SortOption
import com.privatevault.app.domain.repository.CategoryRepository
import com.privatevault.app.domain.usecase.credential.GetCredentialsUseCase
import com.privatevault.app.domain.usecase.credential.ToggleFavoriteUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VaultUiState(
    val searchQuery: String = "",
    val selectedCategoryId: String? = null,
    val onlyFavorites: Boolean = false,
    val sortOption: SortOption = SortOption.DATE_UPDATED_DESC,
    val categories: List<Category> = emptyList(),
    val credentials: List<Credential> = emptyList(),
    val isLoading: Boolean = false
)

class AllCredentialsViewModel(
    private val getCredentialsUseCase: GetCredentialsUseCase,
    private val categoryRepository: CategoryRepository,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    initialCategoryId: String? = null,
    initialOnlyFavorites: Boolean = false
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategoryId = MutableStateFlow<String?>(initialCategoryId)
    private val onlyFavorites = MutableStateFlow(initialOnlyFavorites)
    private val sortOption = MutableStateFlow(SortOption.DATE_UPDATED_DESC)

    private val _uiState = MutableStateFlow(
        VaultUiState(
            selectedCategoryId = initialCategoryId,
            onlyFavorites = initialOnlyFavorites
        )
    )
    val uiState: StateFlow<VaultUiState> = _uiState.asStateFlow()

    init {
        observeData()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeData() {
        viewModelScope.launch {
            categoryRepository.getAllCategories().collect { cats ->
                _uiState.update { it.copy(categories = cats) }
            }
        }

        viewModelScope.launch {
            combine(
                searchQuery,
                selectedCategoryId,
                onlyFavorites,
                sortOption
            ) { query, catId, favs, sort ->
                FilterParams(query, catId, favs, sort)
            }.flatMapLatest { params ->
                getCredentialsUseCase(
                    query = params.query,
                    categoryId = params.categoryId,
                    onlyFavorites = params.onlyFavorites,
                    sortOption = params.sortOption
                )
            }.collect { creds ->
                _uiState.update {
                    it.copy(
                        credentials = creds,
                        searchQuery = searchQuery.value,
                        selectedCategoryId = selectedCategoryId.value,
                        onlyFavorites = onlyFavorites.value,
                        sortOption = sortOption.value
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun selectCategory(categoryId: String?) {
        selectedCategoryId.value = if (selectedCategoryId.value == categoryId) null else categoryId
    }

    fun toggleFavoritesOnly() {
        onlyFavorites.value = !onlyFavorites.value
    }

    fun setSortOption(option: SortOption) {
        sortOption.value = option
    }

    fun toggleFavorite(credentialId: String, currentFavorite: Boolean) {
        viewModelScope.launch {
            toggleFavoriteUseCase(credentialId, !currentFavorite)
        }
    }

    private data class FilterParams(
        val query: String,
        val categoryId: String?,
        val onlyFavorites: Boolean,
        val sortOption: SortOption
    )
}
