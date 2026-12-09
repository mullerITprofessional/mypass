package com.privatevault.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "custom_fields",
    foreignKeys = [
        ForeignKey(
            entity = CredentialEntity::class,
            parentColumns = ["id"],
            childColumns = ["credentialId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("credentialId")
    ]
)
data class CustomFieldEntity(
    @PrimaryKey
    val id: String,
    val credentialId: String,
    val fieldName: String,
    val fieldValue: String, // Encrypted if isSensitive is true
    val fieldType: String,
    val isSensitive: Boolean
)
