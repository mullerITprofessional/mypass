package com.privatevault.app.domain.model

enum class SortOption(val displayName: String) {
    TITLE_ASC("Title (A-Z)"),
    TITLE_DESC("Title (Z-A)"),
    DATE_UPDATED_DESC("Recently Updated"),
    DATE_ADDED_DESC("Recently Added")
}
