package com.privatevault.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "credentials",
    indices = [
        Index("categoryId"),
        Index("isFavorite"),
        Index("createdAt"),
        Index("updatedAt")
    ]
)
data class CredentialEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val categoryId: String,
    val websiteUrl: String?,
    val ipAddress: String?,
    val email: String?,
    val username: String?,
    val password: String?, // Encrypted with vault key
    val port: Int?,
    val notes: String?,    // Encrypted with vault key
    val isFavorite: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)
