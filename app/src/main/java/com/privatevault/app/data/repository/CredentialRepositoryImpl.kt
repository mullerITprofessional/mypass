package com.privatevault.app.data.repository

import com.privatevault.app.data.crypto.AesGcmEncryption
import com.privatevault.app.data.local.entity.CredentialEntity
import com.privatevault.app.data.local.entity.CustomFieldEntity
import com.privatevault.app.domain.model.Category
import com.privatevault.app.domain.model.Credential
import com.privatevault.app.domain.model.CustomField
import com.privatevault.app.domain.model.FieldType
import com.privatevault.app.domain.repository.CredentialRepository
import com.privatevault.app.security.VaultSessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class CredentialRepositoryImpl(
    private val sessionManager: VaultSessionManager
) : CredentialRepository {

    private fun getDao() = sessionManager.getDatabase().credentialDao()
    private fun getCustomFieldDao() = sessionManager.getDatabase().customFieldDao()
    private fun getCategoryDao() = sessionManager.getDatabase().categoryDao()
    private fun getKey() = sessionManager.getEncryptionKey()

    override fun getAllCredentials(): Flow<List<Credential>> {
        return sessionManager.vaultState.flatMapLatest { state ->
            if (state !is com.privatevault.app.domain.model.VaultState.Unlocked) {
                flowOf(emptyList())
            } else {
                combine(
                    getDao().getAllCredentials(),
                    getCategoryDao().getAllCategories()
                ) { entities, catEntities ->
                    val categoryMap = catEntities.associate { catEntity ->
                        catEntity.id to Category(
                            id = catEntity.id,
                            name = catEntity.name,
                            icon = catEntity.icon,
                            color = catEntity.color,
                            isDefault = catEntity.isDefault
                        )
                    }

                    entities.map { entity ->
                        val fields = getCustomFieldDao().getFieldsForCredentialDirect(entity.id)
                        mapEntityToDomain(entity, fields, categoryMap[entity.categoryId])
                    }
                }
            }
        }.flowOn(Dispatchers.IO)
    }

    override fun getCredentialById(id: String): Flow<Credential?> {
        return sessionManager.vaultState.flatMapLatest { state ->
            if (state !is com.privatevault.app.domain.model.VaultState.Unlocked) {
                flowOf(null)
            } else {
                combine(
                    getDao().getCredentialById(id),
                    getCustomFieldDao().getFieldsForCredential(id),
                    getCategoryDao().getAllCategories()
                ) { entity, fieldEntities, catEntities ->
                    if (entity == null) return@combine null

                    val category = catEntities.firstOrNull { it.id == entity.categoryId }?.let {
                        Category(
                            id = it.id,
                            name = it.name,
                            icon = it.icon,
                            color = it.color,
                            isDefault = it.isDefault
                        )
                    }
                    mapEntityToDomain(entity, fieldEntities, category)
                }
            }
        }.flowOn(Dispatchers.IO)
    }

    override fun getFavorites(): Flow<List<Credential>> {
        return sessionManager.vaultState.flatMapLatest { state ->
            if (state !is com.privatevault.app.domain.model.VaultState.Unlocked) {
                flowOf(emptyList())
            } else {
                combine(
                    getDao().getFavoriteCredentials(),
                    getCategoryDao().getAllCategories()
                ) { entities, catEntities ->
                    val categoryMap = catEntities.associate { catEntity ->
                        catEntity.id to Category(
                            id = catEntity.id,
                            name = catEntity.name,
                            icon = catEntity.icon,
                            color = catEntity.color,
                            isDefault = catEntity.isDefault
                        )
                    }
                    entities.map { entity ->
                        val fields = getCustomFieldDao().getFieldsForCredentialDirect(entity.id)
                        mapEntityToDomain(entity, fields, categoryMap[entity.categoryId])
                    }
                }
            }
        }.flowOn(Dispatchers.IO)
    }

    override fun getRecentlyAdded(limit: Int): Flow<List<Credential>> {
        return sessionManager.vaultState.flatMapLatest { state ->
            if (state !is com.privatevault.app.domain.model.VaultState.Unlocked) {
                flowOf(emptyList())
            } else {
                combine(
                    getDao().getRecentlyAdded(limit),
                    getCategoryDao().getAllCategories()
                ) { entities, catEntities ->
                    val categoryMap = catEntities.associate { catEntity ->
                        catEntity.id to Category(
                            id = catEntity.id,
                            name = catEntity.name,
                            icon = catEntity.icon,
                            color = catEntity.color,
                            isDefault = catEntity.isDefault
                        )
                    }
                    entities.map { entity ->
                        val fields = getCustomFieldDao().getFieldsForCredentialDirect(entity.id)
                        mapEntityToDomain(entity, fields, categoryMap[entity.categoryId])
                    }
                }
            }
        }.flowOn(Dispatchers.IO)
    }

    override fun getTotalCount(): Flow<Int> {
        return sessionManager.vaultState.flatMapLatest { state ->
            if (state !is com.privatevault.app.domain.model.VaultState.Unlocked) {
                flowOf(0)
            } else {
                getDao().getTotalCount()
            }
        }.flowOn(Dispatchers.IO)
    }

    override fun getFavoritesCount(): Flow<Int> {
        return sessionManager.vaultState.flatMapLatest { state ->
            if (state !is com.privatevault.app.domain.model.VaultState.Unlocked) {
                flowOf(0)
            } else {
                getDao().getFavoritesCount()
            }
        }.flowOn(Dispatchers.IO)
    }

    override suspend fun saveCredential(credential: Credential) = withContext(Dispatchers.IO) {
        val key = getKey()
        val encryptedPassword = credential.password?.let {
            if (it.isNotEmpty()) AesGcmEncryption.encryptStringToBase64(it, key) else null
        }
        val encryptedNotes = credential.notes?.let {
            if (it.isNotEmpty()) AesGcmEncryption.encryptStringToBase64(it, key) else null
        }

        val entity = CredentialEntity(
            id = credential.id,
            title = credential.title.trim(),
            categoryId = credential.categoryId,
            websiteUrl = credential.websiteUrl?.trim()?.ifEmpty { null },
            ipAddress = credential.ipAddress?.trim()?.ifEmpty { null },
            email = credential.email?.trim()?.ifEmpty { null },
            username = credential.username?.trim()?.ifEmpty { null },
            password = encryptedPassword,
            port = credential.port,
            notes = encryptedNotes,
            isFavorite = credential.isFavorite,
            createdAt = credential.createdAt,
            updatedAt = System.currentTimeMillis()
        )

        getDao().insertCredential(entity)

        // Save custom fields
        getCustomFieldDao().deleteFieldsForCredential(credential.id)
        if (credential.customFields.isNotEmpty()) {
            val fieldEntities = credential.customFields.map { field ->
                val fieldValueToStore = if (field.isSensitive && field.fieldValue.isNotEmpty()) {
                    AesGcmEncryption.encryptStringToBase64(field.fieldValue, key)
                } else {
                    field.fieldValue
                }
                CustomFieldEntity(
                    id = field.id,
                    credentialId = credential.id,
                    fieldName = field.fieldName.trim(),
                    fieldValue = fieldValueToStore,
                    fieldType = field.fieldType.name,
                    isSensitive = field.isSensitive
                )
            }
            getCustomFieldDao().insertFields(fieldEntities)
        }
    }

    override suspend fun updateCredential(credential: Credential) {
        saveCredential(credential)
    }

    override suspend fun deleteCredential(credential: Credential) = withContext(Dispatchers.IO) {
        getDao().deleteCredentialById(credential.id)
    }

    override suspend fun deleteCredentialById(id: String) = withContext(Dispatchers.IO) {
        getDao().deleteCredentialById(id)
    }

    override suspend fun toggleFavorite(id: String, isFavorite: Boolean) = withContext(Dispatchers.IO) {
        getDao().updateFavoriteStatus(id, isFavorite, System.currentTimeMillis())
    }

    private fun mapEntityToDomain(
        entity: CredentialEntity,
        customFieldEntities: List<CustomFieldEntity>,
        category: Category?
    ): Credential {
        val key = try { getKey() } catch (e: Exception) { ByteArray(0) }

        val decryptedPassword = entity.password?.let {
            try {
                if (key.isNotEmpty()) AesGcmEncryption.decryptStringFromBase64(it, key) else "[Locked]"
            } catch (e: Exception) {
                "[Decryption Error]"
            }
        }

        val decryptedNotes = entity.notes?.let {
            try {
                if (key.isNotEmpty()) AesGcmEncryption.decryptStringFromBase64(it, key) else ""
            } catch (e: Exception) {
                ""
            }
        }

        val customFields = customFieldEntities.map { fieldEntity ->
            val resolvedValue = if (fieldEntity.isSensitive && key.isNotEmpty()) {
                try {
                    AesGcmEncryption.decryptStringFromBase64(fieldEntity.fieldValue, key)
                } catch (e: Exception) {
                    "[Decryption Error]"
                }
            } else {
                fieldEntity.fieldValue
            }

            CustomField(
                id = fieldEntity.id,
                credentialId = fieldEntity.credentialId,
                fieldName = fieldEntity.fieldName,
                fieldValue = resolvedValue,
                fieldType = FieldType.fromString(fieldEntity.fieldType),
                isSensitive = fieldEntity.isSensitive
            )
        }

        return Credential(
            id = entity.id,
            title = entity.title,
            categoryId = entity.categoryId,
            websiteUrl = entity.websiteUrl,
            ipAddress = entity.ipAddress,
            email = entity.email,
            username = entity.username,
            password = decryptedPassword,
            port = entity.port,
            notes = decryptedNotes,
            isFavorite = entity.isFavorite,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
            customFields = customFields,
            category = category
        )
    }
}
