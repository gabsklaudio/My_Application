
package com.example.myapplication.data

import kotlinx.serialization.Serializable

// Representa um livro da biblioteca
@Serializable
data class Book(
    val id: String,
    val title: String,
    val author: String? = null,
    val publicationYear: Int? = null,
    val description: String? = null,
    val category: String? = null,

    // Controle de exemplares
    val totalCopies: Int = 1,
    val availableCopies: Int = totalCopies,

    // Identificador da imagem da capa
    val coverKey: String? = null
) {
    // Verifica se existe algum exemplar disponível
    val isAvailable: Boolean
        get() = availableCopies > 0
}
