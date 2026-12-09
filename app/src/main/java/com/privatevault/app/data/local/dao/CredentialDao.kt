package com.privatevault.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.privatevault.app.data.local.entity.CredentialEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CredentialDao {

    @Query("SELECT * FROM credentials ORDER BY updatedAt DESC")
    fun getAllCredentials(): Flow<List<CredentialEntity>>

    @Query("SELECT * FROM credentials WHERE id = :id")
    fun getCredentialById(id: String): Flow<CredentialEntity?>

    @Query("SELECT * FROM credentials WHERE id = :id")
    suspend fun getCredentialByIdDirect(id: String): CredentialEntity?

    @Query("SELECT * FROM credentials WHERE categoryId = :categoryId ORDER BY updatedAt DESC")
    fun getCredentialsByCategory(categoryId: String): Flow<List<CredentialEntity>>

    @Query("SELECT * FROM credentials WHERE isFavorite = 1 ORDER BY updatedAt DESC")
    fun getFavoriteCredentials(): Flow<List<CredentialEntity>>

    @Query("SELECT * FROM credentials ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentlyAdded(limit: Int = 5): Flow<List<CredentialEntity>>

    @Query("SELECT COUNT(*) FROM credentials")
    fun getTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM credentials WHERE isFavorite = 1")
    fun getFavoritesCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM credentials WHERE categoryId = :categoryId")
    fun getCountByCategory(categoryId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCredential(credential: CredentialEntity)

    @Update
    suspend fun updateCredential(credential: CredentialEntity)

    @Delete
    suspend fun deleteCredential(credential: CredentialEntity)

    @Query("DELETE FROM credentials WHERE id = :id")
    suspend fun deleteCredentialById(id: String)

    @Query("UPDATE credentials SET isFavorite = :isFavorite, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateFavoriteStatus(id: String, isFavorite: Boolean, updatedAt: Long)
}
