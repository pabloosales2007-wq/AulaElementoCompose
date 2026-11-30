package com.example.elementos

import android.app.DatePickerDialog
import android.graphics.ImageDecoder
import android.widget.DatePicker

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Abc
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.elementos.ui.theme.ElementosTheme
import com.example.elementos.ui.theme.Titulo
import com.example.elementos.ui.theme.semFoco
import android.icu.util.Calendar
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale


@Composable

fun SeletorDeImagens(
    bitmap: ImageBitmap?,
    bitmapMudanca: (ImageBitmap) -> Unit
) {

    val contexto = LocalContext.current //Obtendo quem chama esse elemento
    var caminhoDaImagem by remember { mutableStateOf<Uri?>(null) } // Criando o caminho da imagem
    val seletorDeImagemLancador = rememberLauncherForActivityResult( // chamando o seletor de Imagem
        ActivityResultContracts.PickVisualMedia() //Abrindo o seletor e colocando o caminho na imagem
    ) {

            caminho ->
        caminhoDaImagem = caminho
    }
    LaunchedEffect(caminhoDaImagem) {
        caminhoDaImagem?.let { caminho ->
            try {
                val novoBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val caminhoDeImagemPassada =
                        ImageDecoder.createSource(contexto.contentResolver, caminho)
                    ImageDecoder.decodeBitmap(caminhoDeImagemPassada).asImageBitmap()
                } else MediaStore.Images.Media.getBitmap(contexto.contentResolver, caminho)
                    .asImageBitmap()
                bitmapMudanca(novoBitmap)
            } catch (e: Exception) {
                Toast.makeText(contexto, e.message, Toast.LENGTH_LONG).show()
            }
        }
    }
    val obterAtividade: () -> Unit = {
        seletorDeImagemLancador.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .clickable { obterAtividade() },
                shape = CircleShape,
                color = Titulo
            ) {
                if (bitmap != null) Image(
                    bitmap = bitmap,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    contentDescription = "Foto do Livro"
                )
                else Image(
                    imageVector = Icons.Default.Book,
                    contentDescription = "Sem image",
                    Modifier
                        .padding(24.dp)
                        .fillMaxSize()
                )
            }
            TextButton(onClick = { obterAtividade() }) { Text("Selecione uma imagem") }

        }
    }
}

@Composable
fun selecaoradioButton(
    lista: List<String>, // Parametros - 1 - rotulo 2,3 - Mudança 4 - Especifico do Elemento
    valorAtual: String,
    novoValor: (String) -> Unit
) {
    lista.forEach { item ->
        RadioButton(
            selected = valorAtual == item,
            onClick = { novoValor(item) }
        )
        Text(item, modifier = Modifier.padding(end = 16.dp))
    }
}

@Composable
fun comboBox(
    opcoes: List<String>,
    opcaoSelecionada: String,
    selecionada: (String) -> Unit,
    rotulo: String
) {
    var expandido by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = opcaoSelecionada,
            onValueChange = {},
            label = { Text(rotulo) },
            readOnly = true,
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = { Icon(Icons.Default.LocationOn, rotulo, tint = Titulo) }
        )
        Box(
            modifier = Modifier
                .matchParentSize() // vai herdar as configurações e tamanhos do pai
            .clickable { expandido = true }
                .background(Color.Transparent)
        )
        DropdownMenu(
            expanded = expandido, onDismissRequest = { expandido = false },
            modifier = Modifier.fillMaxWidth(0.92F)
        ) {
            opcoes.forEach { opcao ->
                DropdownMenuItem(
                    text = { Text(opcao) },
                    onClick =
                        {
                            selecionada(opcao)
                            expandido = false // Quando voce toca no elemento
                        }

                )
            }
        }
    }

}

/**
 * Campo de seleção de data
 *
 * @param valor Valor atual da data
 * @param dataSelecionada Data que o usuário selecionou
 * @param rotulo Dica do que precisa fazer com o usuário
 * @return Retorna a data selecionada do usuário
 */
@Composable
fun campoData(
    valor: String,
    dataSelecionada: (String) -> Unit,
    rotulo: String
) {
    val contexto = LocalContext.current
    val calendario = Calendar.getInstance()

    val seletorDeDataPopUp = DatePickerDialog(
        contexto,
        { _: DatePicker, ano: Int, mes: Int, dia: Int ->
            dataSelecionada("$dia/${mes + 1}/$ano")
        },
        calendario.get(Calendar.YEAR),
        calendario.get(Calendar.MONTH),
        calendario.get(Calendar.DAY_OF_MONTH)
    )

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = valor,
            onValueChange = {},
            label = { Text(rotulo) },
            readOnly = true,
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = rotulo,
                    tint = Titulo
                )
            }
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable {
                    seletorDeDataPopUp.show()
                }
        )
    }
}

/**
 * Cria um espaço vertical entre os elementos.
 * @param tamanho Define a altura do espaço em dp.
 */
@Composable
fun Espaco(tamanho: Int) {
    Spacer(
        modifier = Modifier.height(
            tamanho.dp
        )
    )
}

/**
 * Cria um título na tela.
 * @param texto Texto que será exibido.
 * @param tamanho Define o tamanho da fonte em sp.
 */
@Composable
fun Titulo(texto: String, tamanho: Int) {
    Text(
        text = texto,
        modifier = Modifier
            .fillMaxWidth(),
        fontSize = tamanho.sp,
        color = Titulo,
        fontWeight = FontWeight.SemiBold
    )
}

/**
 * Cria um elemento visual de campo, onde o usuario pode digitar
 *
 * Param rotulo Indica do que o usuario vai digitar
 * param valorAtual Valor que se encontra no campo
 * Param valorAMUdar Valor que vai passar a ter depois de digitado
 * Return Valor que foi digitado
 */
@Composable
fun CampoTexto(
    rotulo: String, valorAtual: String, valorAMudar: (String) -> Unit,
    icone: ImageVector
) {
    //TextField
    OutlinedTextField( //elemento mais minimalista
        value = valorAtual,
        label = { Text(rotulo) },
        onValueChange = valorAMudar,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = semFoco,
            focusedBorderColor = Titulo,
            focusedLabelColor = Titulo,
            unfocusedLabelColor = semFoco
        ),
        modifier = Modifier.fillMaxWidth(),
        trailingIcon = { Icon(icone, rotulo, tint = Titulo) }

    )

}


/**
 * Organiza e contém os elementos visuais da tela.
 * @param valorDeEspacamentoInicial Espaçamento inicial fornecido pelo Scaffold.
 */
@Composable
fun ContendoElementos(valorDeEspacamentoInicial: PaddingValues) {
    val lembrarRolagem = rememberScrollState()
    Column(
        modifier = Modifier
            .padding(
                valorDeEspacamentoInicial

            )
            .padding(horizontal = 16.dp)
            .fillMaxHeight()
            .verticalScroll(lembrarRolagem)
    ) {
        Titulo("Cadastro da Livraria", 32)
        Espaco(32)
        var imagem by remember { mutableStateOf<ImageBitmap?>(null) }
        SeletorDeImagens(imagem, { imagem = it })
        Titulo("Cadastro de Livros", 20)
        var titulo by remember { mutableStateOf("") }
        CampoTexto(
            rotulo = "Digite o titulo",
            titulo,
            valorAMudar = { it -> titulo = it },
            Icons.Default.Abc

        )

        var autor by remember { mutableStateOf("") }
        CampoTexto(
            rotulo = "Digite o nome do autor",
            autor,
            valorAMudar = { it -> autor = it },
            Icons.Default.Person

        )

        var lancamento by remember { mutableStateOf("") }
        campoData(
            lancamento,
            { novaData -> lancamento = novaData },
            "Selecione uma data"
        )

        var descricao by remember { mutableStateOf("") }
        CampoTexto(
            rotulo = "Digite a descrição",
            descricao,
            valorAMudar = { it -> descricao = it },
            Icons.Default.Description

        )

        var editora by remember { mutableStateOf("") }
        CampoTexto(
            rotulo = "Digite a Editora",
            editora,
            valorAMudar = { it -> editora = it },
            ImageVector.vectorResource(R.drawable.editora)

        )

        var quantidade by remember { mutableStateOf("") }
        CampoTexto(
            rotulo = "Digite a quantidade de livros",
            quantidade,
            valorAMudar = { it -> quantidade = it },
            Icons.Default.Numbers

        )

        var preco by remember { mutableStateOf("") }
        CampoTexto(
            rotulo = "Digite o preço",
            preco,
            valorAMudar = { it -> preco = it },
            Icons.Default.Payment

        )

        var isbn by remember { mutableStateOf("") }
        CampoTexto(
            rotulo = "Digite o ISBN",
            isbn,
            valorAMudar = { it -> isbn = it },
            Icons.Default.Info

        )

        var opcaoSelecionada by remember { mutableStateOf("") }

        comboBox(
            listOf("Biblioteca Lapa", "Biblioteca Osasco", "Biblioteca Morumbi"),
            opcaoSelecionada,
            { opcaoSelecionada = it },
            "Seleciona a biblioteca que vai alocar"

        )
        var status by remember { mutableStateOf("") }
        Row(
            verticalAlignment = Alignment.CenterVertically, modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            selecaoradioButton(
                listOf("Disponivel", "Emprestado"),
                status,
            ) { status = it }


        }
        var aceito by remember { mutableStateOf(false) }
        var mostrarDialogo by remember { mutableStateOf(false) }
        Row(
            modifier = Modifier
                .clickable {
                    mostrarDialogo = true
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = aceito,
                onCheckedChange = { aceito = it },
            )
            Text(
                "Leia as condições para armazenamento do livro e esteja de acordo para estocar",
                modifier = Modifier
                    .padding(start = 8.dp)
            )
        }
        if (mostrarDialogo)
            AlertDialog(
                title = { Text("Termos de armazenamento") },
                onDismissRequest = { mostrarDialogo = false },
                text = { Text("Os termos são os termos") },
                confirmButton = {
                    TextButton(onClick = {
                        aceito = true
                        mostrarDialogo = false
                    }) {
                        Text("Compreendo")
                    }
                },
                dismissButton =
                    {
                        TextButton(
                            onClick = { aceito = false }
                        )
                        {
                            Text("Impossível Armazenar")
                        }
                    }
            )

    }

}


/**
 * Exibe uma prévia da tela de cadastro no Android Studio.
 */
@Preview
@Composable

fun TelaPrevista() {
    ElementosTheme() {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) { it ->
            ContendoElementos(it)

        }

    }
}


