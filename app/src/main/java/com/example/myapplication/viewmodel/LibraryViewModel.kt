
package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope

import com.example.myapplication.data.Book
import com.example.myapplication.data.BookRepository
import com.example.myapplication.data.LibraryData
import com.example.myapplication.data.Loan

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
    val loans: List<Loan> = emptyList(),

    val errorMessage: String? = null,

    // Estado do cadastro
    val isSavingBook: Boolean = false,
    val saveMessage: String? = null,
    val saveMessageIsError: Boolean = false,

    // Estado das outras operações
    val isProcessingOperation: Boolean = false,
    val operationMessage: String? = null,
    val operationMessageIsError: Boolean = false
) {

    // Quantidade total de exemplares
    val totalCopies: Int
        get() = books.sumOf { it.totalCopies }

    // Quantidade de exemplares disponíveis
    val availableCopies: Int
        get() = books.sumOf { it.availableCopies }

    // Quantidade de exemplares emprestados
    val borrowedCopies: Int
        get() = totalCopies - availableCopies

    // Quantidade de empréstimos ativos
    val activeLoansCount: Int
        get() = loans.count { it.isActive }
}

// ViewModel principal da biblioteca
class LibraryViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = BookRepository(application)

    // Estado privado
    private val _uiState = MutableStateFlow(LibraryUiState())

    // Estado público observado pelas telas
    val uiState: StateFlow<LibraryUiState> =
        _uiState.asStateFlow()

    init {
        loadBooks()
    }

    // Atualiza os dados da interface
    private fun updateLibraryData(data: LibraryData) {
        _uiState.update { currentState ->
            currentState.copy(
                books = data.books,
                loans = data.loans,

                booksStatus = if (data.books.isEmpty()) {
                    BooksStatus.EMPTY
                } else {
                    BooksStatus.SUCCESS
                },

                errorMessage = null
            )
        }
    }

    // CARREGAR LIVROS E EMPRÉSTIMOS
    fun loadBooks() {
        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    booksStatus = BooksStatus.LOADING,
                    errorMessage = null
                )
            }

            try {
                val data = repository.getLibraryData()

                updateLibraryData(data)

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        booksStatus = BooksStatus.ERROR,
                        errorMessage =
                            "Não foi possível carregar os dados da biblioteca."
                    )
                }
            }
        }
    }

    // CADASTRAR LIVRO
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
                val data = repository.addBookAndGetData(book)

                updateLibraryData(data)

                _uiState.update {
                    it.copy(
                        isSavingBook = false,
                        saveMessage = "Livro cadastrado com sucesso!",
                        saveMessageIsError = false
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSavingBook = false,
                        saveMessage =
                            "Não foi possível cadastrar o livro.",
                        saveMessageIsError = true
                    )
                }
            }
        }
    }

    // EXCLUIR LIVRO

    // EXCLUIR LIVRO
    fun deleteBook(
        bookId: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isProcessingOperation = true,
                    operationMessage = null,
                    operationMessageIsError = false
                )
            }

            try {
                val data = repository.deleteBook(bookId)

                updateLibraryData(data)

                _uiState.update {
                    it.copy(
                        isProcessingOperation = false,
                        operationMessage = "Livro excluído com sucesso!",
                        operationMessageIsError = false
                    )
                }

                // Executa somente depois da exclusão bem-sucedida
                onSuccess()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isProcessingOperation = false,
                        operationMessage =
                            e.message ?: "Não foi possível excluir o livro.",
                        operationMessageIsError = true
                    )
                }
            }
        }
    }

    // REALIZAR EMPRÉSTIMO
    fun borrowBook(
        bookId: String,
        borrowerName: String,
        dueAtMillis: Long? = null
    ) {
        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isProcessingOperation = true,
                    operationMessage = null,
                    operationMessageIsError = false
                )
            }

            try {
                val data = repository.borrowBook(
                    bookId = bookId,
                    borrowerName = borrowerName,
                    dueAtMillis = dueAtMillis
                )

                updateLibraryData(data)

                _uiState.update {
                    it.copy(
                        isProcessingOperation = false,
                        operationMessage =
                            "Empréstimo realizado com sucesso!",
                        operationMessageIsError = false
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isProcessingOperation = false,
                        operationMessage =
                            e.message ?: "Não foi possível realizar o empréstimo.",
                        operationMessageIsError = true
                    )
                }
            }
        }
    }

    // REGISTRAR DEVOLUÇÃO
    fun returnLoan(loanId: String) {
        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isProcessingOperation = true,
                    operationMessage = null,
                    operationMessageIsError = false
                )
            }

            try {
                val data = repository.returnLoan(loanId)

                updateLibraryData(data)

                _uiState.update {
                    it.copy(
                        isProcessingOperation = false,
                        operationMessage =
                            "Devolução registrada com sucesso!",
                        operationMessageIsError = false
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isProcessingOperation = false,
                        operationMessage =
                            e.message ?: "Não foi possível registrar a devolução.",
                        operationMessageIsError = true
                    )
                }
            }
        }
    }

    // LIMPAR MENSAGENS DO CADASTRO
    fun clearSaveMessage() {
        _uiState.update {
            it.copy(
                saveMessage = null,
                saveMessageIsError = false
            )
        }
    }

    // LIMPAR MENSAGENS DAS OPERAÇÕES
    fun clearOperationMessage() {
        _uiState.update {
            it.copy(
                operationMessage = null,
                operationMessageIsError = false
            )
        }
    }
}
