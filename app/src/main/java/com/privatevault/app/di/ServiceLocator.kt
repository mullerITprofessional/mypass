package com.privatevault.app.di

import android.annotation.SuppressLint
import android.content.Context
import com.privatevault.app.data.crypto.KeyStoreManager
import com.privatevault.app.data.repository.CategoryRepositoryImpl
import com.privatevault.app.data.repository.CredentialRepositoryImpl
import com.privatevault.app.data.repository.SecurityPreferencesRepositoryImpl
import com.privatevault.app.domain.repository.CategoryRepository
import com.privatevault.app.domain.repository.CredentialRepository
import com.privatevault.app.domain.repository.SecurityPreferencesRepository
import com.privatevault.app.domain.usecase.category.DeleteCategoryUseCase
import com.privatevault.app.domain.usecase.category.GetCategoriesUseCase
import com.privatevault.app.domain.usecase.category.SaveCategoryUseCase
import com.privatevault.app.domain.usecase.credential.DeleteCredentialUseCase
import com.privatevault.app.domain.usecase.credential.GetCredentialByIdUseCase
import com.privatevault.app.domain.usecase.credential.GetCredentialsUseCase
import com.privatevault.app.domain.usecase.credential.SaveCredentialUseCase
import com.privatevault.app.domain.usecase.credential.ToggleFavoriteUseCase
import com.privatevault.app.domain.usecase.security.BiometricAuthUseCase
import com.privatevault.app.domain.usecase.security.ChangeMasterPasswordUseCase
import com.privatevault.app.domain.usecase.security.EvaluatePasswordStrengthUseCase
import com.privatevault.app.domain.usecase.security.GeneratePasswordUseCase
import com.privatevault.app.domain.usecase.security.SetupMasterPasswordUseCase
import com.privatevault.app.domain.usecase.security.UnlockVaultUseCase
import com.privatevault.app.security.BiometricHelper
import com.privatevault.app.security.VaultSessionManager

@SuppressLint("StaticFieldLeak")
object ServiceLocator {

    private var appContext: Context? = null

    fun init(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext
        }
    }

    private fun getContext(): Context {
        return appContext ?: throw IllegalStateException("ServiceLocator has not been initialized.")
    }

    // Security & Data Repositories
    val securityPrefs: SecurityPreferencesRepository by lazy {
        SecurityPreferencesRepositoryImpl(getContext())
    }

    val sessionManager: VaultSessionManager by lazy {
        VaultSessionManager(getContext(), securityPrefs)
    }

    val keyStoreManager: KeyStoreManager by lazy {
        KeyStoreManager()
    }

    val biometricHelper: BiometricHelper by lazy {
        BiometricHelper(getContext())
    }

    val credentialRepository: CredentialRepository by lazy {
        CredentialRepositoryImpl(sessionManager)
    }

    val categoryRepository: CategoryRepository by lazy {
        CategoryRepositoryImpl(sessionManager)
    }

    // Use cases
    val getCredentialsUseCase by lazy { GetCredentialsUseCase(credentialRepository) }
    val getCredentialByIdUseCase by lazy { GetCredentialByIdUseCase(credentialRepository) }
    val saveCredentialUseCase by lazy { SaveCredentialUseCase(credentialRepository) }
    val deleteCredentialUseCase by lazy { DeleteCredentialUseCase(credentialRepository) }
    val toggleFavoriteUseCase by lazy { ToggleFavoriteUseCase(credentialRepository) }

    val getCategoriesUseCase by lazy { GetCategoriesUseCase(categoryRepository) }
    val saveCategoryUseCase by lazy { SaveCategoryUseCase(categoryRepository) }
    val deleteCategoryUseCase by lazy { DeleteCategoryUseCase(categoryRepository) }

    val generatePasswordUseCase by lazy { GeneratePasswordUseCase() }
    val evaluatePasswordStrengthUseCase by lazy { EvaluatePasswordStrengthUseCase() }
    val setupMasterPasswordUseCase by lazy { SetupMasterPasswordUseCase(securityPrefs, sessionManager) }
    val unlockVaultUseCase by lazy { UnlockVaultUseCase(securityPrefs, sessionManager) }
    val changeMasterPasswordUseCase by lazy { ChangeMasterPasswordUseCase(securityPrefs, sessionManager) }
    val biometricAuthUseCase by lazy { BiometricAuthUseCase(keyStoreManager, securityPrefs, sessionManager) }
}
