
package com.example.myapplication.data
// dados dos livros
import kotlinx.serialization.Serializable

@Serializable
data class Book(
    val id: String,
    val title: String,
    val author: String? = null, //string? texto pode ser nulo
    val publicationYear: Int? = null, // number pode ser null
    val description: String? = null,
    val category: String? = null,
    val isAvailable: Boolean = true
)