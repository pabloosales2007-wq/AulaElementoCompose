package com.example.elementos

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.elementos.bancodedados.controlador.excluirLivro
import com.example.elementos.bancodedados.controlador.obterLivro
import com.example.elementos.bancodedados.modelos.Livro
import com.example.elementos.ui.theme.ElementosTheme
import com.example.elementos.visulizador.EditarLivro
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class VisualizarLivro : ComponentActivity() {
    private var livroEstado = mutableStateOf<Livro?>(null)
    private var carregadoEstado = mutableStateOf(true)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ElementosTheme {
                Scaffold(modifier = Modifier.fillMaxSize().statusBarsPadding()) { it ->
                    VisualizarConteudoLivro(
                        livro = livroEstado.value,
                        carregado = carregadoEstado.value,
                        padding = it
                    )
                }
            }
        }

    }
    override fun onResume() {
        super.onResume()
        carregarDadosDoBanco()
    }

    private fun carregarDadosDoBanco() {
        val uid = intent.getStringExtra("uid") ?: ""
        if (uid.isBlank()) {
            livroEstado.value = null
            carregadoEstado.value = false
            return
        }
        carregadoEstado.value = true
        GlobalScope.launch {
            val resultado = obterLivro(uid)
            withContext(Dispatchers.Main) {
                livroEstado.value = resultado
                carregadoEstado.value = false
            }
        }
    }



    @Composable
    fun VisualizarConteudoLivro(
        livro: Livro?,
        carregado: Boolean,
        padding: PaddingValues
    ) {
        val contexto = LocalContext.current
        val escopo = rememberCoroutineScope()

        when {
            carregado -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            livro == null -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Livro não encontrado")
            }

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = """
                    Título: ${livro.titulo}
                    Autor: ${livro.autor}
                    Gênero: ${livro.genero}
                    Editora: ${livro.editora}
                    ISBN: ${livro.isbn}
                    Quantidade: ${livro.quantidade}
                    Data de cadastro: ${livro.dataCadastro ?: "N/A"}
                    Data de publicação: ${livro.dataPublicacao ?: "N/A"}
                """.trimIndent(),
                    fontSize = 16.sp
                )

                Button(
                    onClick = {
                        val intensao = Intent(contexto, EditarLivro::class.java).apply {
                            putExtra("uid", livro.uid)
                        }
                        contexto.startActivity(intensao)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Editar") }
                Button(
                    onClick = {
                        val uid = livro.uid
                        if (uid.isNotBlank()) {
                            escopo.launch {
                                val resultado = excluirLivro(uid)
                                if (resultado == "Ok") {
                                    Toast.makeText(contexto, "Livro excluido", Toast.LENGTH_LONG)
                                        .show()

                                } else {
                                    Toast.makeText(contexto, resultado, Toast.LENGTH_LONG).show()
                                    (contexto as? Activity)?.finish()
                                }
                            }
                        }
                    },
                    Modifier.fillMaxWidth()
                ) { Text("Excluir") }

            }
        }
    }
}

