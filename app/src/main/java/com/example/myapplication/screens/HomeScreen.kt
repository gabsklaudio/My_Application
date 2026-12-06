
package com.example.myapplication.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.data.Book
import com.example.myapplication.viewmodel.BooksStatus
import com.example.myapplication.viewmodel.LibraryUiState

private val Background = Color(0xFFF6F5EF)
private val ForestGreen = Color(0xFF315C4A)
private val DarkText = Color(0xFF28352E)

// Tela principal da biblioteca
@Composable
fun HomeScreen(
    uiState: LibraryUiState,
    onRetry: () -> Unit,
    onAddBook: () -> Unit,
    onBookClick: (Book) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {

        // Cabeçalho
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "BIBLIOTECA DA GABS",
                    color = ForestGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Sua nova história começa aqui.",
                    color = DarkText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 28.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onAddBook,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestGreen
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("+ Novo")
            }
        }

        // Resumo da biblioteca
        Text(
            text = "RESUMO DA BIBLIOTECA",
            color = ForestGreen,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SummaryCard(
                title = "Total",
                value = uiState.totalCopies,
                modifier = Modifier.weight(1f)
            )

            SummaryCard(
                title = "Disponíveis",
                value = uiState.availableCopies,
                modifier = Modifier.weight(1f)
            )

            SummaryCard(
                title = "Emprestados",
                value = uiState.borrowedCopies,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Título do catálogo
        Text(
            text = "Catálogo de livros",
            color = DarkText,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "${uiState.books.size} títulos cadastrados",
            color = Color.Gray,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )

        // Estados da operação assíncrona
        when (uiState.booksStatus) {

            // CARREGAMENTO
            BooksStatus.LOADING -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = ForestGreen)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Carregando livros...")
                }
            }

            // SUCESSO
            BooksStatus.SUCCESS -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(
                        items = uiState.books,
                        key = { book -> book.id }
                    ) { book ->
                        BookCard(
                            book = book,
                            onClick = { onBookClick(book) }
                        )
                    }
                }
            }

            // LISTA VAZIA
            BooksStatus.EMPTY -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("📚", fontSize = 48.sp)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Nenhum livro cadastrado",
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    Text(
                        text = "Adicione o primeiro livro da biblioteca.",
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onAddBook,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForestGreen
                        )
                    ) {
                        Text("Cadastrar livro")
                    }
                }
            }

            // ERRO
            BooksStatus.ERROR -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Não foi possível carregar o catálogo.",
                        color = DarkText,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = uiState.errorMessage ?: "Tente novamente.",
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForestGreen
                        )
                    ) {
                        Text("Tentar novamente")
                    }
                }
            }
        }
    }
}

// Cartão de resumo das quantidades
@Composable
private fun SummaryCard(
    title: String,
    value: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(95.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value.toString(),
                color = DarkText,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = title,
                color = Color.Gray,
                fontSize = 10.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// Seleciona a capa correta do livro
@Composable
private fun BookCover(
    coverKey: String?,
    title: String,
    modifier: Modifier = Modifier
) {

    // Identifica livros antigos que não possuem coverKey
    val resolvedCoverKey = coverKey ?: when {
        title.contains("Senhor dos Anéis", ignoreCase = true) ->
            "lord_of_the_rings"

        title.contains("Harry Potter", ignoreCase = true) ->
            "harry_potter"

        title.contains("Pequeno Príncipe", ignoreCase = true) ->
            "little_prince"

        else -> null
    }

    // Localiza a imagem no drawable
    val coverResource = when (resolvedCoverKey) {

        "lord_of_the_rings" ->
            R.drawable.cover_lord_of_the_rings

        "harry_potter" ->
            R.drawable.cover_harry_potter

        "little_prince" ->
            R.drawable.cover_little_prince

        else -> null
    }

    // Exibe a imagem ou uma capa padrão
    if (coverResource != null) {

        Image(
            painter = painterResource(id = coverResource),
            contentDescription = "Capa de $title",
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(
                RoundedCornerShape(10.dp)
            )
        )

    } else {

        Box(
            modifier = modifier
                .background(
                    Color(0xFFE5EDE5),
                    RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "📖",
                fontSize = 32.sp
            )
        }
    }
}

// Cartão individual de cada livro
@Composable
fun BookCard(
    book: Book,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Capa do livro
            BookCover(
                coverKey = book.coverKey,
                title = book.title,
                modifier = Modifier.size(
                    width = 76.dp,
                    height = 108.dp
                )
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = book.title,
                    color = DarkText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = book.author ?: "Autor não informado",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = book.category ?: "Sem categoria",
                    color = ForestGreen,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${book.availableCopies} de ${book.totalCopies} disponíveis",
                    color = if (book.availableCopies > 0) {
                        ForestGreen
                    } else {
                        Color(0xFFB3261E)
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = if (book.availableCopies > 0) {
                        "Disponível para empréstimo"
                    } else {
                        "Todos emprestados"
                    },
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }
        }
    }
}
