
package com.example.myapplication.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay

import com.example.myapplication.screens.HomeScreen
import com.example.myapplication.screens.DetailsScreen
import com.example.myapplication.screens.RegisterScreen
import com.example.myapplication.viewmodel.LibraryViewModel

// Identifica as três telas do aplicativo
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

    // Pilha de navegação: começa na tela inicial
    val backStack = remember {
        mutableStateListOf<LibraryRoute>(
            LibraryRoute.Home
        )
    }

    // Exibe a tela correspondente à rota atual
    NavDisplay(
        backStack = backStack,

        onBack = {
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
        },

        entryProvider = { route ->

            when (route) {

                // Tela inicial: catálogo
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

                // Tela de detalhes
                is LibraryRoute.Details -> {

                    val selectedBook = uiState.books.find {
                        it.id == route.bookId
                    }

                    NavEntry(route) {

                        DetailsScreen(
                            book = selectedBook,
                            onBack = {
                                backStack.removeLastOrNull()
                            }
                        )
                    }
                }

                // Tela de cadastro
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
                            backStack.removeLastOrNull()
                        }
                    )
                }
            }
        }
    )
}
