
package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.Book
import com.example.myapplication.data.BookRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Estados possíveis do catálogo
enum class BooksStatus {
    LOADING,
    SUCCESS,
    EMPTY,
    ERROR
}

// Estado completo da interface
data class LibraryUiState(
    val booksStatus: BooksStatus = BooksStatus.LOADING,
    val books: List<Book> = emptyList(),
    val errorMessage: String? = null,
    val isSavingBook: Boolean = false,
    val saveMessage: String? = null,
    val saveMessageIsError: Boolean = false
)

// ViewModel da biblioteca
class LibraryViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = BookRepository(application)

    // Estado privado que pode ser alterado pelo ViewModel
    private val _uiState = MutableStateFlow(LibraryUiState())

    // Estado público para as telas consultarem
    val uiState: StateFlow<LibraryUiState> =
        _uiState.asStateFlow()

    init {
        loadBooks()
    }

    // Buscar os livros
    fun loadBooks() {
        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    booksStatus = BooksStatus.LOADING,
                    errorMessage = null
                )
            }

            try {
                val books = repository.getBooks()

                _uiState.update {
                    it.copy(
                        books = books,
                        booksStatus = if (books.isEmpty()) {
                            BooksStatus.EMPTY
                        } else {
                            BooksStatus.SUCCESS
                        },
                        errorMessage = null
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        booksStatus = BooksStatus.ERROR,
                        errorMessage = "Não foi possível carregar os livros."
                    )
                }
            }
        }
    }

    // Cadastrar um novo livro
    fun addBook(book: Book) {
        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isSavingBook = true,
                    saveMessage = null,
                    saveMessageIsError = false
                )
            }

            try {
                val updatedBooks = repository.addBook(book)

                _uiState.update {
                    it.copy(
                        books = updatedBooks,
                        booksStatus = if (updatedBooks.isEmpty()) {
                            BooksStatus.EMPTY
                        } else {
                            BooksStatus.SUCCESS
                        },
                        isSavingBook = false,
                        saveMessage = "Livro cadastrado com sucesso!",
                        saveMessageIsError = false,
                        errorMessage = null
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSavingBook = false,
                        saveMessage = "Não foi possível cadastrar o livro.",
                        saveMessageIsError = true
                    )
                }
            }
        }
    }

    // Limpar mensagens exibidas na interface
    fun clearSaveMessage() {
        _uiState.update {
            it.copy(
                saveMessage = null,
                saveMessageIsError = false
            )
        }
    }
}
