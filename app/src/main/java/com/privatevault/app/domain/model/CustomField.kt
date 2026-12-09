package com.privatevault.app.domain.model

import java.util.UUID

data class CustomField(
    val id: String = UUID.randomUUID().toString(),
    val credentialId: String = "",
    val fieldName: String,
    val fieldValue: String,
    val fieldType: FieldType = FieldType.TEXT,
    val isSensitive: Boolean = fieldType.isSensitiveByDefault
)
