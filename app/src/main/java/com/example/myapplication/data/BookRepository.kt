
package com.example.myapplication.data

import android.content.Context
import java.io.File
import java.util.UUID

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

import kotlinx.serialization.json.Json

// Dados completos da biblioteca
data class LibraryData(
    val books: List<Book>,
    val loans: List<Loan>
)

class BookRepository(context: Context) {

    // Arquivos privados de armazenamento
    private val booksFile = File(
        context.applicationContext.filesDir,
        "books.json"
    )

    private val loansFile = File(
        context.applicationContext.filesDir,
        "loans.json"
    )

    // Evita alterações simultâneas nos arquivos
    private val mutex = Mutex()

    // Configuração da serialização JSON
    private val json = Json {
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
                "totalCopies": 3,
                "availableCopies": 3,
                "coverKey": "lord_of_the_rings"
            },
            {
                "id": "2",
                "title": "Harry Potter e a Pedra Filosofal",
                "author": "J.K. Rowling",
                "publicationYear": 1997,
                "description": "A história de um jovem bruxo.",
                "category": "Fantasia",
                "totalCopies": 3,
                "availableCopies": 3,
                "coverKey": "harry_potter"
            },
            {
                "id": "3",
                "title": "O Pequeno Príncipe",
                "author": "Antoine de Saint-Exupéry",
                "publicationYear": 1943,
                "description": "Uma história sobre amizade e descobertas.",
                "category": "Literatura",
                "totalCopies": 2,
                "availableCopies": 2,
                "coverKey": "little_prince"
            }
        ]
    """.trimIndent()

    // Lê os livros armazenados
    private fun readBooks(): List<Book> {

        if (!booksFile.exists()) {
            booksFile.writeText(initialBooksJson)
        }

        return json.decodeFromString<List<Book>>(
            booksFile.readText()
        )
    }

    // Lê o histórico de empréstimos
    private fun readLoans(): List<Loan> {

        if (!loansFile.exists()) {
            loansFile.writeText("[]")
        }

        return json.decodeFromString<List<Loan>>(
            loansFile.readText()
        )
    }

    // Salva a lista de livros
    private fun saveBooks(books: List<Book>) {
        booksFile.writeText(
            json.encodeToString(books)
        )
    }

    // Salva o histórico de empréstimos
    private fun saveLoans(loans: List<Loan>) {
        loansFile.writeText(
            json.encodeToString(loans)
        )
    }
    // Retorna todos os dados da biblioteca
    suspend fun getLibraryData(): LibraryData = // suspend permite que a função seja chaamda em uma coroutine
        withContext(Dispatchers.IO) {
            mutex.withLock {
                // Carrega os dados existentes
                val loans = readLoans()
                val books = readBooks()
                // Atualiza os livros antigos sem perder empréstimos
                val migratedBooks = migrateStandardBooks(
                    books = books,
                    loans = loans
                )
                LibraryData(
                    books = migratedBooks,
                    loans = loans
                )
            }
        }
    // Mantém compatibilidade com a versão anterior do ViewModel
    suspend fun getBooks(): List<Book> {
        return getLibraryData().books
    }
    // Cadastra um novo livro
    suspend fun addBook(book: Book): List<Book> {
        return addBookAndGetData(book).books
    }
    // Cadastra e retorna todos os dados atualizados
    suspend fun addBookAndGetData(book: Book): LibraryData =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val books = readBooks()
                val loans = readLoans()
                val updatedBooks = books + book
                saveBooks(updatedBooks)
                LibraryData(
                    books = updatedBooks,
                    loans = loans
                )
            }
        }
    // Exclui um livro
    suspend fun deleteBook(bookId: String): LibraryData =
        withContext(Dispatchers.IO) {
            mutex.withLock {

                val books = readBooks()
                val loans = readLoans()
                val book = books.find {
                    it.id == bookId
                } ?: throw IllegalArgumentException(
                    "Livro não encontrado."
                )
                // Impede excluir livros com empréstimos pendentes
                val hasActiveLoans = loans.any {
                    it.bookId == bookId && it.isActive
                }
                if (hasActiveLoans) {
                    throw IllegalStateException(
                        "Não é possível excluir um livro com empréstimos pendentes."
                    )
                }
                val updatedBooks = books.filterNot {
                    it.id == book.id
                }
                saveBooks(updatedBooks)
                LibraryData(
                    books = updatedBooks,
                    loans = loans
                )
            }
        }
    // Registra um empréstimo
    suspend fun borrowBook(
        bookId: String,
        borrowerName: String,
        dueAtMillis: Long? = null
    ): LibraryData =
        withContext(Dispatchers.IO) {
            mutex.withLock {

                require(borrowerName.isNotBlank()) {
                    "Informe o nome da pessoa que fará o empréstimo."
                }
                val books = readBooks()
                val loans = readLoans()
                val bookIndex = books.indexOfFirst {
                    it.id == bookId
                }
                if (bookIndex == -1) {
                    throw IllegalArgumentException(
                        "Livro não encontrado."
                    )
                }
                val book = books[bookIndex]
                // Verifica se existe exemplar disponível
                if (book.availableCopies <= 0) {
                    throw IllegalStateException(
                        "Não existem exemplares disponíveis."
                    )
                }
                // Cria o registro do empréstimo
                val newLoan = Loan(
                    id = UUID.randomUUID().toString(),
                    bookId = bookId,
                    borrowerName = borrowerName.trim(),
                    borrowedAtMillis = System.currentTimeMillis(),
                    dueAtMillis = dueAtMillis,
                    returnedAtMillis = null
                )
                // Diminui um exemplar disponível
                val updatedBook = book.copy(
                    availableCopies = book.availableCopies - 1
                )
                val updatedBooks = books.toMutableList().apply {
                    this[bookIndex] = updatedBook
                }
                val updatedLoans = loans + newLoan
                saveBooks(updatedBooks)
                saveLoans(updatedLoans)
                LibraryData(
                    books = updatedBooks,
                    loans = updatedLoans
                )
            }
        }
    // Migração dos livros padrões cadastrados na versão antiga
    private fun migrateStandardBooks(
        books: List<Book>,
        loans: List<Loan>
    ): List<Book> {
        var changed = false
        val migratedBooks = books.map { book ->
            // Identifica os três livros que já vinham no catálogo
            val standardInfo = when (book.id) {

                "1" -> "lord_of_the_rings" to 3

                "2" -> "harry_potter" to 3

                "3" -> "little_prince" to 2

                else -> null
            }
            if (standardInfo != null && book.coverKey == null) {
                // Conta os empréstimos que ainda não foram devolvidos
                val activeLoans = loans.count {
                    it.bookId == book.id && it.isActive
                }
                val desiredTotal = maxOf(
                    standardInfo.second,
                    activeLoans
                )
                changed = true
                book.copy(
                    totalCopies = desiredTotal,
                    availableCopies = desiredTotal - activeLoans,
                    coverKey = standardInfo.first
                )
            } else {
                book
            }
        }
        // Salva somente se houve necessidade de migração
        if (changed) {
            saveBooks(migratedBooks)
        }
        return migratedBooks
    }
    // Registra a devolução
    suspend fun returnLoan(loanId: String): LibraryData =
        withContext(Dispatchers.IO) {
            mutex.withLock {

                val books = readBooks()
                val loans = readLoans()
                val loan = loans.find {
                    it.id == loanId
                } ?: throw IllegalArgumentException(
                    "Empréstimo não encontrado."
                )
                // Impede devolver duas vezes
                if (!loan.isActive) {
                    throw IllegalStateException(
                        "Este empréstimo já foi devolvido."
                    )
                }
                val bookIndex = books.indexOfFirst {
                    it.id == loan.bookId
                }
                if (bookIndex == -1) {
                    throw IllegalStateException(
                        "Livro vinculado ao empréstimo não encontrado."
                    )
                }
                val book = books[bookIndex]

                // Devolve um exemplar ao catálogo
                val updatedBook = book.copy(
                    availableCopies = (
                            book.availableCopies + 1
                            ).coerceAtMost(book.totalCopies)
                )
                val updatedBooks = books.toMutableList().apply {
                    this[bookIndex] = updatedBook
                }
                // Atualiza a data de devolução
                val updatedLoans = loans.map { currentLoan ->
                    if (currentLoan.id == loanId) {
                        currentLoan.copy(
                            returnedAtMillis =
                                System.currentTimeMillis()
                        )
                    } else {
                        currentLoan
                    }
                }
                saveBooks(updatedBooks)
                saveLoans(updatedLoans)
                LibraryData(
                    books = updatedBooks,
                    loans = updatedLoans
                )
            }
        }
}
