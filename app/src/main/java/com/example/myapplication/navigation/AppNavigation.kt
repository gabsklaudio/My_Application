
package com.example.myapplication.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay

import com.example.myapplication.screens.HomeScreen
import com.example.myapplication.screens.DetailsScreen
import com.example.myapplication.screens.RegisterScreen
import com.example.myapplication.viewmodel.LibraryViewModel

// Identifica as telas do aplicativo
private sealed interface LibraryRoute {

    data object Home : LibraryRoute

    data object Register : LibraryRoute

    data class Details(
        val bookId: String
    ) : LibraryRoute
}

// Aplicativo e navegação principal
@Composable
fun LibraryApp() {

    // Obtém o ViewModel da biblioteca
    val viewModel: LibraryViewModel = viewModel()

    // Observa as mudanças do estado
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Pilha de navegação
    val backStack = remember {
        mutableStateListOf<LibraryRoute>(
            LibraryRoute.Home
        )
    }

    // Controla a navegação entre as telas
    NavDisplay(
        backStack = backStack,

        onBack = {
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
        },

        entryProvider = { route ->

            when (route) {

                // TELA INICIAL: CATÁLOGO
                LibraryRoute.Home -> NavEntry(route) {

                    HomeScreen(
                        uiState = uiState,

                        onRetry = {
                            viewModel.loadBooks()
                        },

                        onAddBook = {
                            viewModel.clearSaveMessage()
                            backStack.add(LibraryRoute.Register)
                        },

                        onBookClick = { book ->
                            backStack.add(
                                LibraryRoute.Details(book.id)
                            )
                        }
                    )
                }

                // TELA DE DETALHES
                is LibraryRoute.Details -> NavEntry(route) {

                    // Busca o livro usando o estado mais recente
                    val selectedBook = uiState.books.find {
                        it.id == route.bookId
                    }

                    DetailsScreen(
                        book = selectedBook,

                        onBack = {
                            if (backStack.size > 1) {
                                backStack.removeLastOrNull()
                            }
                        },

                        // Histórico de empréstimos
                        loans = uiState.loans,

                        // Estado das operações
                        isProcessing = uiState.isProcessingOperation,

                        operationMessage = uiState.operationMessage,

                        operationMessageIsError =
                            uiState.operationMessageIsError,

                        // Realizar empréstimo
                        onBorrow = { bookId, borrowerName ->
                            viewModel.borrowBook(
                                bookId = bookId,
                                borrowerName = borrowerName
                            )
                        },

                        // Registrar devolução
                        onReturn = { loanId ->
                            viewModel.returnLoan(loanId)
                        },

                        // Excluir livro
                        onDelete = { bookId ->
                            viewModel.deleteBook(bookId) {
                                if (backStack.size > 1) {
                                    backStack.removeLastOrNull()
                                }
                            }
                        },

                        // Limpar mensagens anteriores
                        onClearOperationMessage = {
                            viewModel.clearOperationMessage()
                        }
                    )
                }

                // TELA DE CADASTRO
                LibraryRoute.Register -> NavEntry(route) {

                    RegisterScreen(
                        isSaving = uiState.isSavingBook,

                        saveMessage = uiState.saveMessage,

                        saveMessageIsError =
                            uiState.saveMessageIsError,

                        onSaveBook = { book ->
                            viewModel.addBook(book)
                        },

                        onBack = {
                            viewModel.clearSaveMessage()

                            if (backStack.size > 1) {
                                backStack.removeLastOrNull()
                            }
                        }
                    )
                }
            }
        }
    )
}
