package com.privatevault.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.privatevault.app.data.local.dao.CategoryDao
import com.privatevault.app.data.local.dao.CredentialDao
import com.privatevault.app.data.local.dao.CustomFieldDao
import com.privatevault.app.data.local.entity.CategoryEntity
import com.privatevault.app.data.local.entity.CredentialEntity
import com.privatevault.app.data.local.entity.CustomFieldEntity

@Database(
    entities = [
        CredentialEntity::class,
        CustomFieldEntity::class,
        CategoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun credentialDao(): CredentialDao
    abstract fun customFieldDao(): CustomFieldDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        const val DATABASE_NAME = "private_vault_secure.db"
    }
}
