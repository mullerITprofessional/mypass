package com.privatevault.app.data.repository

import com.privatevault.app.data.local.entity.CategoryEntity
import com.privatevault.app.domain.model.Category
import com.privatevault.app.domain.repository.CategoryRepository
import com.privatevault.app.security.VaultSessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class CategoryRepositoryImpl(
    private val sessionManager: VaultSessionManager
) : CategoryRepository {

    private fun getCategoryDao() = sessionManager.getDatabase().categoryDao()
    private fun getCredentialDao() = sessionManager.getDatabase().credentialDao()

    override fun getAllCategories(): Flow<List<Category>> {
        return sessionManager.vaultState.flatMapLatest { state ->
            if (state !is com.privatevault.app.domain.model.VaultState.Unlocked) {
                flowOf(emptyList())
            } else {
                combine(
                    getCategoryDao().getAllCategories(),
                    getCredentialDao().getAllCredentials()
                ) { categories, credentials ->
                    val counts = credentials.groupingBy { it.categoryId }.eachCount()
                    categories.map { entity ->
                        Category(
                            id = entity.id,
                            name = entity.name,
                            icon = entity.icon,
                            color = entity.color,
                            isDefault = entity.isDefault,
                            itemCount = counts[entity.id] ?: 0
                        )
                    }
                }
            }
        }.flowOn(Dispatchers.IO)
    }

    override fun getCategoryById(id: String): Flow<Category?> {
        return sessionManager.vaultState.flatMapLatest { state ->
            if (state !is com.privatevault.app.domain.model.VaultState.Unlocked) {
                flowOf(null)
            } else {
                combine(
                    getCategoryDao().getCategoryById(id),
                    getCredentialDao().getCountByCategory(id)
                ) { entity, count ->
                    entity?.let {
                        Category(
                            id = it.id,
                            name = it.name,
                            icon = it.icon,
                            color = it.color,
                            isDefault = it.isDefault,
                            itemCount = count
                        )
                    }
                }
            }
        }.flowOn(Dispatchers.IO)
    }

    override fun getCategoryCount(): Flow<Int> {
        return sessionManager.vaultState.flatMapLatest { state ->
            if (state !is com.privatevault.app.domain.model.VaultState.Unlocked) {
                flowOf(0)
            } else {
                getCategoryDao().getCount()
            }
        }.flowOn(Dispatchers.IO)
    }

    override suspend fun saveCategory(category: Category) = withContext(Dispatchers.IO) {
        val entity = CategoryEntity(
            id = category.id,
            name = category.name.trim(),
            icon = category.icon,
            color = category.color,
            isDefault = category.isDefault
        )
        getCategoryDao().insertCategory(entity)
    }

    override suspend fun updateCategory(category: Category) = withContext(Dispatchers.IO) {
        val entity = CategoryEntity(
            id = category.id,
            name = category.name.trim(),
            icon = category.icon,
            color = category.color,
            isDefault = category.isDefault
        )
        getCategoryDao().updateCategory(entity)
    }

    override suspend fun deleteCategory(category: Category) = withContext(Dispatchers.IO) {
        // Only non-default categories can be deleted
        if (!category.isDefault) {
            val entity = CategoryEntity(
                id = category.id,
                name = category.name,
                icon = category.icon,
                color = category.color,
                isDefault = category.isDefault
            )
            getCategoryDao().deleteCategory(entity)
        }
    }
}
