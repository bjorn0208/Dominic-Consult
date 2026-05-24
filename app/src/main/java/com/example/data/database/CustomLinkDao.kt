package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomLinkDao {
    @Query("SELECT * FROM custom_links ORDER BY id DESC")
    fun getAllLinks(): Flow<List<CustomLink>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(link: CustomLink): Long

    @Delete
    suspend fun delete(link: CustomLink)

    @Query("DELETE FROM custom_links WHERE id = :id")
    suspend fun deleteById(id: Int)
}
