package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ensinamentos")
data class Ensinamento(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val conteudo: String,
    val origem: String, // "MANUAL", "ARQUIVO", "CONVERSA"
    val status: String, // "APROVADO", "PENDENTE"
    val dataCriacao: Long = System.currentTimeMillis()
)
