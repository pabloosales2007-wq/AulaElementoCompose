package com.example.elementos

import android.os.Bundle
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.elementos.ui.theme.ElementosTheme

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
                        var carregando by remember {
                            mutableStateOf(false)
                        }

                        Spacer(Modifier.size(8.dp))
                        Button(
                            enabled = !carregando,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {}) {
                            Text("Entrar")
                        }


                    }

                }
            }
        }
    }
}
