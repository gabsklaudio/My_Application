
package com.example.myapplication.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.Book

private val Background = Color(0xFFF6F5EF)
private val ForestGreen = Color(0xFF315C4A)
private val DarkText = Color(0xFF28352E)

@Composable
fun DetailsScreen(
    book: Book?,
    onBack: () -> Unit
) {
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

        Spacer(modifier = Modifier.height(20.dp))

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

        // Capa ilustrativa
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .background(
                    Color(0xFFE5EDE5),
                    RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "📖",
                fontSize = 75.sp
            )
        }

        Spacer(modifier = Modifier.height(25.dp))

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
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 34.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = book.author ?: "Autor não informado",
            color = Color.Gray,
            fontSize = 17.sp
        )

        Spacer(modifier = Modifier.height(25.dp))

        // Informações do livro
        BookInformation(
            label = "Ano de publicação",
            value = book.publicationYear?.toString()
                ?: "Não informado"
        )

        BookInformation(
            label = "Categoria",
            value = book.category ?: "Não informada"
        )

        BookInformation(
            label = "Disponibilidade",
            value = if (book.isAvailable) {
                "Disponível para empréstimo"
            } else {
                "Indisponível"
            }
        )

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Sobre este livro",
            color = DarkText,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = book.description
                ?: "Nenhuma descrição cadastrada.",
            color = Color.DarkGray,
            fontSize = 15.sp,
            lineHeight = 23.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = ForestGreen
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Voltar ao catálogo")
        }
    }
}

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
