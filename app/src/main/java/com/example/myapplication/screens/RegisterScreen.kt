
package com.example.myapplication.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.myapplication.data.Book
import java.util.UUID

private val Background = Color(0xFFF6F5EF)
private val ForestGreen = Color(0xFF315C4A)
private val DarkText = Color(0xFF28352E)

@Composable
fun RegisterScreen(
    isSaving: Boolean,
    saveMessage: String?,
    saveMessageIsError: Boolean,
    onSaveBook: (Book) -> Unit,
    onBack: () -> Unit
) {

    // Campos do formulário
    var title by rememberSaveable { mutableStateOf("") }
    var author by rememberSaveable { mutableStateOf("") }
    var year by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }

    // Quantidade de exemplares
    var copies by rememberSaveable { mutableStateOf("1") }

    // Controle de erros
    var titleError by rememberSaveable { mutableStateOf(false) }
    var yearError by rememberSaveable { mutableStateOf(false) }
    var copiesError by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        // Voltar
        TextButton(onClick = onBack) {
            Text(
                text = "← Voltar ao catálogo",
                color = ForestGreen
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = "NOVO EXEMPLAR",
            color = ForestGreen,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Cadastrar livro",
            color = DarkText,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Preencha as informações para adicionar um livro ao catálogo.",
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(25.dp))

        // Título obrigatório
        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                titleError = false
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Título do livro *") },
            singleLine = true,
            isError = titleError,
            supportingText = {
                if (titleError) {
                    Text("Informe o título do livro.")
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Autor opcional
        OutlinedTextField(
            value = author,
            onValueChange = { author = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Autor") },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Ano opcional
        OutlinedTextField(
            value = year,
            onValueChange = {
                year = it.filter { char -> char.isDigit() }
                yearError = false
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Ano de publicação") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            isError = yearError,
            supportingText = {
                if (yearError) {
                    Text("Informe um ano válido.")
                } else {
                    Text("Campo opcional")
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Categoria opcional
        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Categoria") },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Descrição opcional
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 110.dp),
            label = { Text("Descrição") },
            minLines = 3,
            maxLines = 5
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Quantidade de exemplares
        Text(
            text = "Quantidade de exemplares *",
            color = DarkText,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "Informe quantos exemplares deste livro existem na biblioteca.",
            color = Color.Gray,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = copies,
            onValueChange = {
                copies = it.filter { char -> char.isDigit() }
                copiesError = false
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Exemplares") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            isError = copiesError,
            supportingText = {
                if (copiesError) {
                    Text("Informe uma quantidade entre 1 e 100.")
                } else {
                    Text("Mínimo: 1 exemplar")
                }
            }
        )

        Spacer(modifier = Modifier.height(25.dp))

        // Botão cadastrar
        Button(
            onClick = {

                val parsedYear = year.toIntOrNull()
                val parsedCopies = copies.toIntOrNull()

                titleError = title.isBlank()

                yearError = year.isNotBlank() &&
                        (parsedYear == null || parsedYear !in 1..2100)

                copiesError = parsedCopies == null ||
                        parsedCopies !in 1..100

                if (!titleError && !yearError && !copiesError) {

                    val newBook = Book(
                        id = UUID.randomUUID().toString(),
                        title = title.trim(),
                        author = author.trim()
                            .takeIf { it.isNotBlank() },
                        publicationYear = parsedYear,
                        description = description.trim()
                            .takeIf { it.isNotBlank() },
                        category = category.trim()
                            .takeIf { it.isNotBlank() },

                        // Inicializa a quantidade de exemplares
                        totalCopies = parsedCopies!!,
                        availableCopies = parsedCopies,

                        // Livro novo recebe a capa padrão
                        coverKey = null
                    )

                    onSaveBook(newBook)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = !isSaving,
            colors = ButtonDefaults.buttonColors(
                containerColor = ForestGreen
            ),
            shape = RoundedCornerShape(12.dp)
        ) {

            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Cadastrar livro",
                    fontSize = 16.sp
                )
            }
        }

        // Feedback do cadastro
        if (saveMessage != null) {

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = saveMessage,
                color = if (saveMessageIsError) {
                    Color(0xFFB3261E)
                } else {
                    ForestGreen
                },
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "* Campos obrigatórios",
            color = Color.Gray,
            fontSize = 12.sp
        )
    }
}
