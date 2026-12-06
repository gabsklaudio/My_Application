
package com.example.myapplication.data

import kotlinx.serialization.Serializable

// Representa um empréstimo de livro
@Serializable
data class Loan(
    val id: String,
    val bookId: String,
    val borrowerName: String,

    // Data em que o empréstimo foi realizado
    val borrowedAtMillis: Long,

    // Data prevista para devolução
    val dueAtMillis: Long? = null,

    // Data efetiva de devolução
    // Null significa que o livro ainda não foi devolvido
    val returnedAtMillis: Long? = null
) {
    // Verifica se o empréstimo ainda está ativo
    val isActive: Boolean
        get() = returnedAtMillis == null
}
