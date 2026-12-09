package com.privatevault.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.privatevault.app.data.local.entity.CustomFieldEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomFieldDao {

    @Query("SELECT * FROM custom_fields WHERE credentialId = :credentialId")
    fun getFieldsForCredential(credentialId: String): Flow<List<CustomFieldEntity>>

    @Query("SELECT * FROM custom_fields WHERE credentialId = :credentialId")
    suspend fun getFieldsForCredentialDirect(credentialId: String): List<CustomFieldEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFields(fields: List<CustomFieldEntity>)

    @Query("DELETE FROM custom_fields WHERE credentialId = :credentialId")
    suspend fun deleteFieldsForCredential(credentialId: String)
}
