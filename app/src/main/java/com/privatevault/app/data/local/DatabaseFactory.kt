package com.privatevault.app.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.privatevault.app.data.local.entity.CategoryEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory

object DatabaseFactory {

    val DEFAULT_CATEGORIES = listOf(
        CategoryEntity(
            id = "cat_email",
            name = "Email",
            icon = "email",
            color = 0xFF1E88E5, // Vivid Blue
            isDefault = true
        ),
        CategoryEntity(
            id = "cat_servers",
            name = "Servers",
            icon = "dns",
            color = 0xFF43A047, // Green
            isDefault = true
        ),
        CategoryEntity(
            id = "cat_websites",
            name = "Websites",
            icon = "language",
            color = 0xFFFB8C00, // Amber/Orange
            isDefault = true
        ),
        CategoryEntity(
            id = "cat_tools",
            name = "Tools & Accounts",
            icon = "build",
            color = 0xFF8E24AA, // Purple
            isDefault = true
        ),
        CategoryEntity(
            id = "cat_personal",
            name = "Personal Logins",
            icon = "person",
            color = 0xFF00ACC1, // Cyan
            isDefault = true
        ),
        CategoryEntity(
            id = "cat_other",
            name = "Other",
            icon = "folder",
            color = 0xFF78909C, // Slate Blue-Grey
            isDefault = true
        )
    )

    fun createEncryptedDatabase(
        context: Context,
        encryptionKey: ByteArray
    ): AppDatabase {
        SQLiteDatabase.loadLibs(context)
        val supportFactory = SupportFactory(encryptionKey)

        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .openHelperFactory(supportFactory)
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    // Insert default categories on initial database creation
                    CoroutineScope(Dispatchers.IO).launch {
                        for (cat in DEFAULT_CATEGORIES) {
                            db.execSQL(
                                "INSERT OR IGNORE INTO categories (id, name, icon, color, isDefault) VALUES (?, ?, ?, ?, ?)",
                                arrayOf(cat.id, cat.name, cat.icon, cat.color, if (cat.isDefault) 1 else 0)
                            )
                        }
                    }
                }

                override fun onOpen(db: SupportSQLiteDatabase) {
                    super.onOpen(db)
                    // Ensure foreign keys are enforced in SQLite
                    db.execSQL("PRAGMA foreign_keys=ON;")
                    // Ensure default categories exist
                    for (cat in DEFAULT_CATEGORIES) {
                        db.execSQL(
                            "INSERT OR IGNORE INTO categories (id, name, icon, color, isDefault) VALUES (?, ?, ?, ?, ?)",
                            arrayOf(cat.id, cat.name, cat.icon, cat.color, if (cat.isDefault) 1 else 0)
                        )
                    }
                }
            })
            .fallbackToDestructiveMigration()
            .build()
    }
}
