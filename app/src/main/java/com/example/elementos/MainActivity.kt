package com.example.elementos

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Abc
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.elementos.ui.theme.ElementosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ElementosTheme {
                Scaffold(
                    modifier =
                        Modifier.fillMaxSize()
                )
                { innerPadding ->
                    val contexto = LocalContext.current

                    var tenhoPermissaoCamera by remember { mutableStateOf(ContextCompat.checkSelfPermission(contexto,android.Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
                    )

                    }
                    val permissao = rememberLauncherForActivityResult(contract =
                        ActivityResultContracts.RequestPermission(),
                        onResult = {permissaoConfirmada ->
                            tenhoPermissaoCamera = permissaoConfirmada
                        }
                    )
                    LaunchedEffect(Unit) {
                        permissao.launch(android.Manifest.permission.CAMERA)
                    }
                    if (tenhoPermissaoCamera) TelaPrincipal(innerPadding, contexto)
                    else Text("Você não concedeu as permissoes de camera, app lock")

                }
            }
        }
    }
}

@Composable
fun TelaPrincipal(valorDeEspacamentoInicial: PaddingValues, contexto: Context) {
    val lembrarRolagem = rememberScrollState()
    Column(modifier = Modifier.padding(
        valorDeEspacamentoInicial

    )
        .padding(horizontal = 16.dp)
        .fillMaxHeight()
        .verticalScroll(lembrarRolagem)
    ) {
        Titulo("Cadastro da Livraria", 32)
        Espaco(32)
        var imagem by remember { mutableStateOf<ImageBitmap?>(null) }
        SeletorDeImagens(imagem, {imagem = it})
        Titulo("Cadastro de Livros", 20)
        var titulo by remember { mutableStateOf("")  }
        CampoTexto(
            rotulo = "Digite o titulo" ,
            titulo,
            valorAMudar = {it -> titulo = it},
            Icons.Default.Abc

        )

        var autor by remember { mutableStateOf("")  }
        CampoTexto(
            rotulo = "Digite o nome do autor" ,
            autor,
            valorAMudar = {it -> autor = it},
            Icons.Default.Person

        )

        var lancamento by remember { mutableStateOf("") }
        campoData(
            lancamento,
            {novaData -> lancamento = novaData},
            "Selecione uma data"
        )

        var descricao by remember { mutableStateOf("")  }
        CampoTexto(
            rotulo = "Digite a descrição" ,
            descricao,
            valorAMudar = {it -> descricao = it},
            Icons.Default.Description

        )

        var editora by remember { mutableStateOf("")  }
        CampoTexto(
            rotulo = "Digite a Editora" ,
            editora,
            valorAMudar = {it -> editora = it},
            ImageVector.vectorResource(R.drawable.editora)

        )

        var quantidade by remember { mutableStateOf("")  }
        CampoTexto(
            rotulo = "Digite a quantidade de livros" ,
            quantidade,
            valorAMudar = {it -> quantidade = it},
            Icons.Default.Numbers

        )

        var preco by remember { mutableStateOf("")  }
        CampoTexto(
            rotulo = "Digite o preço" ,
            preco,
            valorAMudar = {it -> preco = it},
            Icons.Default.Payment

        )

        var isbn by remember { mutableStateOf("")  }
        CampoTexto(
            rotulo = "Digite o ISBN" ,
            isbn,
            valorAMudar = {it -> isbn = it},
            Icons.Default.Info

        )

        var opcaoSelecionada by remember { mutableStateOf("") }

        comboBox(
            listOf("Biblioteca Lapa", "Biblioteca Osasco", "Biblioteca Morumbi"),
            opcaoSelecionada,
            {opcaoSelecionada = it},
            "Seleciona a biblioteca que vai alocar"

        )

        var  status by remember { mutableStateOf("") }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())){
            selecaoradioButton(listOf("Disponivel", "Emprestado"),
                status,
            ) { status = it}


        }

        var aceito by remember {mutableStateOf(false)}
        var mostrarDialogo by remember { mutableStateOf(false) }
        Row(modifier = Modifier
            .clickable{
                mostrarDialogo = true
            },
            verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = aceito,
                onCheckedChange = {aceito = it},
            )
            Text("Leia as condições para armazenamento do livro e esteja de acordo para estocar",
                modifier = Modifier
                    .padding(start = 8.dp))
        }
        if (mostrarDialogo)
            AlertDialog(
                title = {Text("Termos de armazenamento")},
                onDismissRequest = {mostrarDialogo = false},
                text = {Text("Os termos são os termos")},
                confirmButton = {
                    TextButton(onClick = {aceito = true
                        mostrarDialogo = false}) {
                        Text("Compreendo")
                    }
                },
                dismissButton =
                    {TextButton(
                        onClick = {aceito = false}
                    )
                    {
                        Text("Impossível Armazenar")
                    }
                    }
            )


        Button(onClick = {
            val intensao = Intent(contexto, TelaDeConteudo::class.java)
            intensao.putExtra("Titulo", titulo)
            intensao.putExtra("Autor", autor)
            intensao.putExtra("Editora", editora)

            contexto.startActivity(intensao)
            (contexto as? Activity)?.finish()

        }) {
            Text("Enviando para outra tela")
        }
    }

}





