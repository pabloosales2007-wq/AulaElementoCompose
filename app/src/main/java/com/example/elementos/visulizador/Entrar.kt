package com.example.elementos

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.elementos.bancodedados.ROOM.conexao.BancoDeDados
import com.example.elementos.bancodedados.ROOM.controlador.lerSenhaDescriptografada
import com.example.elementos.bancodedados.ROOM.controlador.salvarCredencial
import com.example.elementos.bancodedados.controlador.acessarPerfil
import com.example.elementos.ui.theme.ElementosTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class Entrar : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ElementosTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(modifier = Modifier.padding(innerPadding)
                        .fillMaxHeight()
                        .padding(8.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        var usuario by remember { mutableStateOf("")  }
                        var senha = rememberTextFieldState()
                        CampoTexto(
                            "Digite seu nome de Usuário:",
                            usuario,
                            {usuario = it},
                            Icons.Default.Person
                        )
                        Spacer(Modifier.size(8.dp))
                        SecureTextField(
                            modifier = Modifier.fillMaxWidth(),
                            state = senha,
                            label = {Text("Digite sua Senha")}
                        )
                        Spacer(Modifier.size(8.dp))
                        var salvar by remember { mutableStateOf(false) }

                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { salvar = !salvar},
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = salvar,
                                onCheckedChange = {salvar = it})
                            Text("Salvar as configurações de entrada?")
                        }

                        var carregando by remember { mutableStateOf(false) }
                        var escopo = rememberCoroutineScope()
                        val contexto = LocalContext.current
                        val dao = remember { BancoDeDados.obterBanco(contexto).credencialDao() }
                        LaunchedEffect(dao){
                            carregando = true
                            val registroSalvo = withContext(Dispatchers.IO) {
                                dao.buscarPorID(1)
                            }
                            if (registroSalvo != null) {
                                usuario = registroSalvo.usuario
                            }
                            try {
                                val senhaDescriptografada = lerSenhaDescriptografada(dao)
                                if (senhaDescriptografada != null){
                                    var senhaTempo = senhaDescriptografada
                                    salvar = true
                                    val funcionario = acessarPerfil(usuario,senhaTempo)
                                    if(funcionario != null) {

                                        val intensao = Intent(contexto, TelaMorta::class.java)
                                        intensao.putExtra("id", funcionario.id)
                                        contexto.startActivity(intensao)
                                        (contexto as? Activity)?.finish()
                                    }
                                }
                            } catch (e: Exception){
                                withContext(Dispatchers.IO) {dao.limpar()}
                                Log.e("Erro ao conectar", e.message.toString())
                            }finally {
                                carregando = false
                            }
                        }

                        Spacer(Modifier.size(8.dp))
                        Button(
                            enabled = !carregando,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                escopo.launch {
                                    carregando = true
                                    try {
                                        val funcionario = withContext(Dispatchers.IO) {
                                            acessarPerfil(usuario, senha.text.toString())
                                        }
                                        if (funcionario == null) {
                                            Toast.makeText(
                                                contexto,
                                                "Nome de Usuario ou Senha incorretos",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        } else {
                                            withContext(Dispatchers.IO) {
                                                if (salvar) salvarCredencial(
                                                    dao = dao,
                                                    nomeUsuario = usuario,
                                                    senhaPura = senha.text.toString()
                                                )
                                                else dao.limpar()
                                            }
                                            val intensao = Intent(contexto, TelaMorta::class.java)
                                            intensao.putExtra("id", funcionario.id)
                                            contexto.startActivity(intensao)
                                            (contexto as? Activity)?.finish()
                                        }
                                    } catch (e: Exception) {
                                        Log.e("Entrar", "Erro ao entrar", e)
                                        Toast.makeText(
                                            contexto,
                                            "Erro: ${e.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    } finally {
                                        carregando = false
                                    }
                                }
                            }
                        ) {
                            Text("Entrar")
                        }


                    }

                }
            }
        }
    }
}
