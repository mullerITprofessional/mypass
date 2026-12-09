package com.privatevault.app.domain.model

sealed interface VaultState {
    data object Uninitialized : VaultState
    data object Locked : VaultState
    data object Unlocked : VaultState
}
