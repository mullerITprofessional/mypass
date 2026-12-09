package com.privatevault.app.domain.usecase.category

import com.privatevault.app.domain.model.Category
import com.privatevault.app.domain.repository.CategoryRepository

class SaveCategoryUseCase(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(category: Category) {
        require(category.name.isNotBlank()) { "Category name cannot be empty" }
        repository.saveCategory(category)
    }
}
