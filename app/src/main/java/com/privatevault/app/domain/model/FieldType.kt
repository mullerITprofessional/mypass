package com.privatevault.app.domain.model

enum class FieldType(val displayName: String, val isSensitiveByDefault: Boolean) {
    TEXT("Text", false),
    SECRET("Password / Secret", true),
    EMAIL("Email", false),
    URL("URL / Link", false),
    PIN("PIN / Code", true),
    SSH_KEY("SSH Key", true),
    API_KEY("API Key / Token", true),
    OTHER("Other", false);

    companion object {
        fun fromString(value: String): FieldType {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: OTHER
        }
    }
}
