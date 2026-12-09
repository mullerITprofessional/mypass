package com.privatevault.app.domain.model

data class Category(
    val id: String,
    val name: String,
    val icon: String,
    val color: Long,
    val isDefault: Boolean = false,
    val itemCount: Int = 0
)
