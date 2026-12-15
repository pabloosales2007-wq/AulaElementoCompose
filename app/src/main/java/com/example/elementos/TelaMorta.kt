package com.example.elementos

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.elementos.bancodedados.ROOM.conexao.BancoDeDados
import com.example.elementos.bancodedados.ROOM.controlador.sairELimparCredenciais
import com.example.elementos.bancodedados.controlador.informacaoFuncionario
import com.example.elementos.ui.theme.ElementosTheme
import kotlinx.coroutines.launch

class TelaMorta : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ElementosTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) { innerPadding ->
                    Column(
                        Modifier
                            .padding(innerPadding)
                            .fillMaxHeight()
                    ) {

                        val id = intent.getIntExtra("id", -1)
                        val contexto = LocalContext.current
                        val dao = remember { BancoDeDados.obterBanco(contexto).credencialDao() }
                        val escopo = rememberCoroutineScope()
                        if (id == -1) {
                            Text("Erro ao obter o funcionario")
                            Button(onClick = {
                                escopo.launch {
                                    sairELimparCredenciais(dao)
                                }
                            }) { Text("Sair") }
                        } else {
                            var texto by remember { mutableStateOf("") }
                            LaunchedEffect(id) {
                                val funcionario = informacaoFuncionario(id)
                                texto = """${funcionario.nomeCompleto}"""
                            }
                            Button(onClick = {
                                val intensao = Intent(contexto,
                                    TelaDeConteudo::class.java)
                                contexto.startActivity(intensao)
                                (contexto as? Activity)?.finish()
                            }) {Text("Tela de Conteudo") }
                            Button(onClick = {
                                val intensao = Intent(contexto,
                                    Entrar::class.java)
                                contexto.startActivity(intensao)
                                (contexto as? Activity)?.finish()
                            }) {Text("Sair") }
                        }
                    }
                }
            }
        }
    }

}

