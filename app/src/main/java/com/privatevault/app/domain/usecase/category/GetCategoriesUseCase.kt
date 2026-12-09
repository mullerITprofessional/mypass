package com.privatevault.app.domain.usecase.category

import com.privatevault.app.domain.model.Category
import com.privatevault.app.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow

class GetCategoriesUseCase(
    private val repository: CategoryRepository
) {
    operator fun invoke(): Flow<List<Category>> {
        return repository.getAllCategories()
    }
}
