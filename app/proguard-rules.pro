# SQLCipher
-keep class net.sqlcipher.** { *; }
-keep class net.sqlcipher.database.** { *; }

# Room
-keep class androidx.room.** { *; }
-dontwarn androidx.room.**

# Bouncy Castle
-keep class org.bouncycastle.** { *; }
-dontwarn org.bouncycastle.**

# Models and Entities
-keep class com.privatevault.app.data.local.entity.** { *; }
-keep class com.privatevault.app.domain.model.** { *; }
