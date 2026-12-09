package com.privatevault.app.presentation.screens.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.privatevault.app.domain.model.Category
import com.privatevault.app.domain.repository.CategoryRepository
import com.privatevault.app.domain.usecase.category.DeleteCategoryUseCase
import com.privatevault.app.domain.usecase.category.GetCategoriesUseCase
import com.privatevault.app.domain.usecase.category.SaveCategoryUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class CategoryManagementUiState(
    val categories: List<Category> = emptyList(),
    val editingCategory: Category? = null,
    val isCreatingNew: Boolean = false,
    val categoryNameToSave: String = "",
    val categoryIconToSave: String = "folder",
    val categoryColorToSave: Long = 0xFF2196F3,
    val errorMessage: String? = null
)

class CategoryManagementViewModel(
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val saveCategoryUseCase: SaveCategoryUseCase,
    private val deleteCategoryUseCase: DeleteCategoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryManagementUiState())
    val uiState: StateFlow<CategoryManagementUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            getCategoriesUseCase().collect { list ->
                _uiState.update { it.copy(categories = list) }
            }
        }
    }

    fun startCreateCategory() {
        _uiState.update {
            it.copy(
                isCreatingNew = true,
                editingCategory = null,
                categoryNameToSave = "",
                categoryIconToSave = "folder",
                categoryColorToSave = 0xFF2196F3,
                errorMessage = null
            )
        }
    }

    fun startEditCategory(category: Category) {
        _uiState.update {
            it.copy(
                isCreatingNew = false,
                editingCategory = category,
                categoryNameToSave = category.name,
                categoryIconToSave = category.icon,
                categoryColorToSave = category.color,
                errorMessage = null
            )
        }
    }

    fun dismissDialog() {
        _uiState.update { it.copy(editingCategory = null, isCreatingNew = false, errorMessage = null) }
    }

    fun onNameChange(name: String) = _uiState.update { it.copy(categoryNameToSave = name) }
    fun onIconChange(icon: String) = _uiState.update { it.copy(categoryIconToSave = icon) }
    fun onColorChange(color: Long) = _uiState.update { it.copy(categoryColorToSave = color) }

    fun saveCategory() {
        val state = _uiState.value
        if (state.categoryNameToSave.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Category name cannot be empty") }
            return
        }

        viewModelScope.launch {
            val cat = if (state.editingCategory != null) {
                state.editingCategory.copy(
                    name = state.categoryNameToSave.trim(),
                    icon = state.categoryIconToSave,
                    color = state.categoryColorToSave
                )
            } else {
                Category(
                    id = "cat_custom_${UUID.randomUUID()}",
                    name = state.categoryNameToSave.trim(),
                    icon = state.categoryIconToSave,
                    color = state.categoryColorToSave,
                    isDefault = false
                )
            }
            saveCategoryUseCase(cat)
            dismissDialog()
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            deleteCategoryUseCase(category)
        }
    }
}
