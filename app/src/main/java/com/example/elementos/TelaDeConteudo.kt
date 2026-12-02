package com.example.elementos


import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TempleHindu
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope

import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.text.font.FontWeight


import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import com.example.elementos.bancodedados.controlador.ListaLivros
import com.example.elementos.bancodedados.modelos.Livro

import com.example.elementos.ui.theme.ElementosTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


class TelaDeConteudo : ComponentActivity() {
    private var listaLivrosEstado = mutableStateOf<List<Livro>>(emptyList())
    private var carregandoEstado = mutableStateOf(true)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)



        enableEdgeToEdge()

        setContent {
            ElementosTheme {
                val contexto = LocalContext.current
                ElementosApp(listaLivrosEstado.value, carregandoEstado.value, contexto)
            }
        }
    }
}


@Composable
fun ElementosApp(listaLivros: List<Livro>, carregando: Boolean, context: Context) {
    var quemEstaSelecionado by remember { mutableStateOf(0) }
    Scaffold(bottomBar = {
        Column() {
            NavigationBar(modifier = Modifier.fillMaxWidth())
            {
                NavigationBarItem(
                    selected = quemEstaSelecionado == 0,
                    onClick = { quemEstaSelecionado = 0 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Book,
                            contentDescription = "Livros",
                            modifier = Modifier.size(32.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Livros",
                            fontWeight = if (quemEstaSelecionado == 0) FontWeight.Bold else
                                FontWeight.Normal
                        )
                    }
                )
                NavigationBarItem(
                    selected = quemEstaSelecionado == 1,
                    onClick = { quemEstaSelecionado = 1 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription =
                                "Pedidos",
                            modifier = Modifier.size(32.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Pedidos",
                            fontWeight = if (quemEstaSelecionado == 1) FontWeight.Bold else
                                FontWeight.Normal
                        )
                    }
                )
            }
        }

    }) { it ->
        Box(
            modifier = Modifier
                .padding(it)
                .fillMaxSize()
        ) {
            when (quemEstaSelecionado) {
                0 -> Column(
                    Modifier
                        .padding(it)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {


                    var listaLivros2 by remember {
                        mutableStateOf<List<Livro>>(emptyList())
                    }

                    var carregando2 by remember {
                        mutableStateOf(true)
                    }

                    LaunchedEffect(Unit) {
                        val livrosDoBanco = withContext(Dispatchers.Main) {
                            ListaLivros()
                        }

                        listaLivros2 = livrosDoBanco
                        carregando2 = false
                    }
                    if (carregando2) CircularProgressIndicator(color = Color.Red)
                    else
                        listaLivros2.forEach { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .size(128.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.Red),
                                onClick = {}
                            ) {
                                Row() {
                                    Image(
                                        imageVector = Icons.Default.Book,
                                        contentDescription = item.titulo,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Column(
                                        Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Titulo",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF003366)
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = null,
                                                tint = Color.Magenta,
                                                modifier = Modifier.size(8.dp)
                                            )
                                            Text(
                                                text = "Autor",
                                                style = MaterialTheme.typography.bodySmall,
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.TempleHindu,
                                                contentDescription = null,
                                                tint = Color.Magenta,
                                                modifier = Modifier.size(8.dp)
                                            )
                                            Text(
                                                text = "Editora",
                                                style = MaterialTheme.typography.bodySmall,
                                            )

                                        }

                                    }


                                }


                            }

                        }
                }
            }
        }
    }
}






