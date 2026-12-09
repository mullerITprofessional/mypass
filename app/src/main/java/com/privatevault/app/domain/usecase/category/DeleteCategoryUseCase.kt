package com.privatevault.app.domain.usecase.category

import com.privatevault.app.domain.model.Category
import com.privatevault.app.domain.repository.CategoryRepository

class DeleteCategoryUseCase(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(category: Category) {
        if (!category.isDefault) {
            repository.deleteCategory(category)
        }
    }
}
