package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface EnsinamentoDao {
    @Query("SELECT * FROM ensinamentos ORDER BY dataCriacao DESC")
    fun getAll(): Flow<List<Ensinamento>>

    @Query("SELECT * FROM ensinamentos WHERE status = :status ORDER BY dataCriacao DESC")
    fun getByStatus(status: String): Flow<List<Ensinamento>>

    @Query("SELECT * FROM ensinamentos WHERE status = 'APROVADO'")
    suspend fun getApprovedDirectly(): List<Ensinamento>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ensinamento: Ensinamento): Long

    @Update
    suspend fun update(ensinamento: Ensinamento)

    @Query("DELETE FROM ensinamentos WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM ensinamentos")
    suspend fun deleteAll()
}
