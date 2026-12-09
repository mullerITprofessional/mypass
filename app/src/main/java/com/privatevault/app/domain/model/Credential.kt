package com.privatevault.app.domain.model

import java.util.UUID

data class Credential(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val categoryId: String,
    val websiteUrl: String? = null,
    val ipAddress: String? = null,
    val email: String? = null,
    val username: String? = null,
    val password: String? = null,
    val port: Int? = null,
    val notes: String? = null,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val customFields: List<CustomField> = emptyList(),
    // Attached resolved category for UI convenience
    val category: Category? = null
)
