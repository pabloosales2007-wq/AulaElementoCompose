package com.example.elementos.visulizador

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.elementos.CampoTexto
import com.example.elementos.bancodedados.controlador.obterLivro
import com.example.elementos.bancodedados.modelos.Livro
import com.example.elementos.visulizador.ui.theme.ElementosTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditarLivro : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val uid = intent.getStringExtra("uid") ?: ""
        enableEdgeToEdge()
        setContent {
            ElementosTheme {
                Scaffold(modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()) { innerPadding
                ->
                    Column(modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding))
                    {
                        var titulo by remember {mutableStateOf("")}
                        var livro by remember { mutableStateOf<Livro?>(null) }
                        LaunchedEffect(uid) {
                            val resultado = obterLivro(uid)
                            withContext(Dispatchers.Main){
                                livro = resultado
                                titulo = livro!!.titulo
                            }
                        }
                        val escopo = rememberCoroutineScope()
                        val  contexto = LocalContext.current
                        CampoTexto("Digite o titulo:", titulo, {titulo = it},
                            Icons.Default.Book)
                        Button(onClick = {
                            escopo.launch(Dispatchers.Main){
                                val livroAtualizado = Livro(
                                    uid = livro!!.uid,
                                    titulo = titulo,
                                    autor = livro!!.autor,
                                    genero = livro!!.genero,
                                    editora = livro!!.editora,
                                    isbn = livro!!.isbn,
                                    quantidade = livro!!.quantidade,
                                    dataCadastro = null,
                                    dataPublicacao = null,
                                    imagem = livro!!.imagem
                                )
                            }

                        }) {Text("Editar") }
                        Button(onClick = {(contexto as? Activity)?.finish()})
                        {Text("Cancelar")}
                    }
                }

            }
        }
    }
}

