package com.example.data.database

import kotlinx.coroutines.flow.Flow

class EnsinamentoRepository(
    private val dao: EnsinamentoDao,
    private val linkDao: CustomLinkDao
) {
    val allEnsinamentos: Flow<List<Ensinamento>> = dao.getAll()
    
    fun getByStatus(status: String): Flow<List<Ensinamento>> = dao.getByStatus(status)

    suspend fun getApprovedDirectly(): List<Ensinamento> = dao.getApprovedDirectly()

    suspend fun insert(ensinamento: Ensinamento): Long = dao.insert(ensinamento)

    suspend fun update(ensinamento: Ensinamento) = dao.update(ensinamento)

    suspend fun deleteById(id: Int) = dao.deleteById(id)

    suspend fun deleteAll() = dao.deleteAll()

    // --- Custom Links CRUD ---
    val allLinks: Flow<List<CustomLink>> = linkDao.getAllLinks()

    suspend fun insertLink(link: CustomLink): Long = linkDao.insert(link)

    suspend fun deleteLink(link: CustomLink) = linkDao.delete(link)

    suspend fun deleteLinkById(id: Int) = linkDao.deleteById(id)
}
