
package com.example.myapplication.data

import android.content.Context
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

class BookRepository(context: Context) {

    // Arquivo que armazenará os livros no celular
    private val booksFile = File(
        context.applicationContext.filesDir,
        "books.json"
    )
    private val json = Json {    // Configuração do JSON
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    // Catálogo inicial da biblioteca
    private val initialBooksJson = """ 
        [
            {
                "id": "1",
                "title": "O Senhor dos Anéis",
                "author": "J.R.R. Tolkien",
                "publicationYear": 1954,
                "description": "Uma aventura pela Terra-média.",
                "category": "Fantasia",
                "isAvailable": true
            },
            {
                "id": "2",
                "title": "Harry Potter e a Pedra Filosofal",
                "author": "J.K. Rowling",
                "publicationYear": 1997,
                "description": "A história de um jovem bruxo.",
                "category": "Fantasia",
                "isAvailable": true
            },
            {
                "id": "3",
                "title": "O Pequeno Príncipe",
                "author": "Antoine de Saint-Exupéry",
                "publicationYear": 1943,
                "description": "Uma história sobre amizade e descobertas.",
                "category": "Literatura",
                "isAvailable": true
            }
        ]
    """.trimIndent()

    // Buscar os livros armazenados
    suspend fun getBooks(): List<Book> =
        withContext(Dispatchers.IO) {

            // Cria o arquivo na primeira execução
            if (!booksFile.exists()) {
                booksFile.writeText(initialBooksJson)
            }

            // Converte o JSON em uma lista de livros
            json.decodeFromString<List<Book>>(
                booksFile.readText()
            )
        }

    // Cadastrar um novo livro
    suspend fun addBook(book: Book): List<Book> =
        withContext(Dispatchers.IO) {

            val currentBooks = if (booksFile.exists()) {
                json.decodeFromString<List<Book>>(
                    booksFile.readText()
                )
            } else {
                emptyList()
            }

            val updatedBooks = currentBooks + book

            // Converte a lista de livros para JSON
            booksFile.writeText(
                json.encodeToString(updatedBooks)
            )

            updatedBooks
        }
}
