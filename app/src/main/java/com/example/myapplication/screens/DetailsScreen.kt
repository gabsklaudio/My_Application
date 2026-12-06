
package com.example.myapplication.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.myapplication.R
import com.example.myapplication.data.Book
import com.example.myapplication.data.Loan

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Background = Color(0xFFF6F5EF)
private val ForestGreen = Color(0xFF315C4A)
private val DarkText = Color(0xFF28352E)

// Tela de detalhes do livro
@Composable
fun DetailsScreen(
    book: Book?,
    onBack: () -> Unit,

    // Novos parâmetros para as operações
    loans: List<Loan> = emptyList(),
    isProcessing: Boolean = false,
    operationMessage: String? = null,
    operationMessageIsError: Boolean = false,
    onBorrow: (String, String) -> Unit = { _, _ -> },
    onReturn: (String) -> Unit = {},
    onDelete: (String) -> Unit = {},
    onClearOperationMessage: () -> Unit = {}
) {

    var showBorrowDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var showDeleteDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var borrowerName by rememberSaveable {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        // Botão voltar
        TextButton(onClick = onBack) {
            Text(
                text = "← Voltar ao catálogo",
                color = ForestGreen
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Verifica se o livro existe
        if (book == null) {

            Text(
                text = "Livro não encontrado.",
                color = DarkText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            return@Column
        }

        // Empréstimos deste livro
        val bookLoans = loans.filter {
            it.bookId == book.id
        }

        val activeLoans = bookLoans.filter {
            it.isActive
        }

        val returnedLoans = bookLoans.filter {
            !it.isActive
        }

        // Capa do livro
        DetailsBookCover(
            book = book,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "DETALHES DO LIVRO",
            color = ForestGreen,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = book.title,
            color = DarkText,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 32.sp
        )

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = book.author ?: "Autor não informado",
            color = Color.Gray,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = book.category ?: "Sem categoria",
            color = ForestGreen,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 20.dp),
            color = Color(0xFFE3E3DC)
        )

        // Informações gerais
        Text(
            text = "Informações do exemplar",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )

        Spacer(modifier = Modifier.height(14.dp))

        BookInformation(
            label = "Ano de publicação",
            value = book.publicationYear?.toString()
                ?: "Não informado"
        )

        BookInformation(
            label = "Quantidade total",
            value = book.totalCopies.toString()
        )

        BookInformation(
            label = "Disponíveis para empréstimo",
            value = book.availableCopies.toString()
        )

        BookInformation(
            label = "Exemplares emprestados",
            value = (book.totalCopies - book.availableCopies).toString()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Sobre este livro",
            color = DarkText,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = book.description
                ?: "Nenhuma descrição cadastrada.",
            color = Color.DarkGray,
            fontSize = 14.sp,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(25.dp))


        if (isProcessing) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = ForestGreen
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Processando operação...",
                    color = ForestGreen,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Mensagens das operações
        if (operationMessage != null) {

            Text(
                text = operationMessage,
                color = if (operationMessageIsError) {
                    Color(0xFFB3261E)
                } else {
                    ForestGreen
                },
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(15.dp))
        }

        // Botão de empréstimo
        Button(
            onClick = {
                borrowerName = ""
                onClearOperationMessage()
                showBorrowDialog = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = book.availableCopies > 0 && !isProcessing,
            colors = ButtonDefaults.buttonColors(
                containerColor = ForestGreen
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (book.availableCopies > 0) {
                    "Realizar empréstimo"
                } else {
                    "Nenhum exemplar disponível"
                }
            )
        }

        // Histórico de empréstimos ativos
        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Empréstimos ativos",
            color = DarkText,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (activeLoans.isEmpty()) {

            Text(
                text = "Não existem empréstimos pendentes.",
                color = Color.Gray,
                fontSize = 13.sp
            )

        } else {

            activeLoans.forEach { loan ->

                LoanCard(
                    loan = loan,
                    isProcessing = isProcessing,
                    onReturn = {
                        onClearOperationMessage()
                        onReturn(loan.id)
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        // Histórico de devoluções
        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Histórico de empréstimos",
            color = DarkText,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (returnedLoans.isEmpty()) {

            Text(
                text = "Nenhuma devolução registrada ainda.",
                color = Color.Gray,
                fontSize = 13.sp
            )

        } else {

            returnedLoans.forEach { loan ->

                ReturnedLoanCard(loan = loan)

                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        // Exclusão do livro
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = {
                onClearOperationMessage()
                showDeleteDialog = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = activeLoans.isEmpty() && !isProcessing,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color(0xFFB3261E)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Excluir livro")
        }

        if (activeLoans.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Este livro possui empréstimos pendentes e não pode ser excluído.",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }

    // Diálogo para realizar empréstimo
    if (showBorrowDialog && book != null) {

        AlertDialog(
            onDismissRequest = {
                if (!isProcessing) {
                    showBorrowDialog = false
                }
            },

            title = {
                Text("Realizar empréstimo")
            },

            text = {
                Column {
                    Text(
                        text = book.title,
                        color = DarkText,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = borrowerName,
                        onValueChange = {
                            borrowerName = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Nome de quem está pegando o livro")
                        },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Exemplares disponíveis: ${book.availableCopies}",
                        color = ForestGreen,
                        fontSize = 12.sp
                    )
                }
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        if (borrowerName.isNotBlank()) {
                            onBorrow(
                                book.id,
                                borrowerName.trim()
                            )

                            showBorrowDialog = false
                            borrowerName = ""
                        }
                    },
                    enabled = borrowerName.isNotBlank() &&
                            !isProcessing
                ) {
                    Text("Confirmar")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showBorrowDialog = false
                    },
                    enabled = !isProcessing
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo de confirmação de exclusão
    if (showDeleteDialog && book != null) {

        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },

            title = {
                Text("Excluir livro?")
            },

            text = {
                Text(
                    text = "Tem certeza de que deseja excluir " +
                            "\"${book.title}\"? Esta ação não poderá ser desfeita."
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(book.id)
                        showDeleteDialog = false
                    },
                    enabled = !isProcessing
                ) {
                    Text(
                        text = "Excluir",
                        color = Color(0xFFB3261E)
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// Imagem da capa
@Composable
private fun DetailsBookCover(
    book: Book,
    modifier: Modifier = Modifier
) {

    val coverKey = book.coverKey ?: when {
        book.title.contains("Senhor dos Anéis", true) ->
            "lord_of_the_rings"

        book.title.contains("Harry Potter", true) ->
            "harry_potter"

        book.title.contains("Pequeno Príncipe", true) ->
            "little_prince"

        else -> null
    }

    val coverResource = when (coverKey) {
        "lord_of_the_rings" ->
            R.drawable.cover_lord_of_the_rings

        "harry_potter" ->
            R.drawable.cover_harry_potter

        "little_prince" ->
            R.drawable.cover_little_prince

        else -> null
    }

    if (coverResource != null) {

        Image(
            painter = painterResource(coverResource),
            contentDescription = "Capa de ${book.title}",
            contentScale = ContentScale.Fit,
            modifier = modifier.clip(
                RoundedCornerShape(18.dp)
            )
        )

    } else {

        Box(
            modifier = modifier
                .background(
                    Color(0xFFE5EDE5),
                    RoundedCornerShape(18.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text("📖", fontSize = 70.sp)
        }
    }
}

// Informações do livro
@Composable
private fun BookInformation(
    label: String,
    value: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp)
    ) {
        Text(
            text = label,
            color = Color.Gray,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = value,
            color = DarkText,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp
        )

        HorizontalDivider(
            modifier = Modifier.padding(top = 10.dp),
            color = Color(0xFFE3E3DC)
        )
    }
}

// Cartão de empréstimo ativo
@Composable
private fun LoanCard(
    loan: Loan,
    isProcessing: Boolean,
    onReturn: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Text(
                text = loan.borrowerName,
                color = DarkText,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Empréstimo: ${formatDate(loan.borrowedAtMillis)}",
                color = Color.Gray,
                fontSize = 12.sp
            )

            Text(
                text = loan.dueAtMillis?.let {
                    "Previsão de devolução: ${formatDate(it)}"
                } ?: "Data de devolução não definida",
                color = Color.Gray,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onReturn,
                enabled = !isProcessing,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Registrar devolução")
            }
        }
    }
}

// Cartão de empréstimo já devolvido
@Composable
private fun ReturnedLoanCard(
    loan: Loan
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Text(
                text = loan.borrowerName,
                color = DarkText,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "Emprestado em: ${formatDate(loan.borrowedAtMillis)}",
                color = Color.Gray,
                fontSize = 12.sp
            )

            loan.returnedAtMillis?.let {
                Text(
                    text = "Devolvido em: ${formatDate(it)}",
                    color = ForestGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// Formatação das datas
private fun formatDate(timestamp: Long): String {
    val formatter = SimpleDateFormat(
        "dd/MM/yyyy",
        Locale("pt", "BR")
    )

    return formatter.format(Date(timestamp))
}
