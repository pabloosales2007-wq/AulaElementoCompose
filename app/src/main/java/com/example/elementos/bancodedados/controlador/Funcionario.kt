package com.example.elementos.bancodedados.controlador

import android.util.Log
import com.example.elementos.bancodedados.conexao.conexaocomobancodedado
import com.example.elementos.bancodedados.conexao.conexaocomobancodedado.conectar
import com.example.elementos.bancodedados.modelos.Funcionario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun acessarPerfil (
    nome : String,
    senha : String
): Funcionario? = withContext(Dispatchers.IO) {
    var funcionario : Funcionario? = null
    try {
        conectar()?.use { conexao ->
            val consulta =  "EXEC acessar ?,?"
            conexao.prepareStatement(consulta).use {
                comunicacao -> comunicacao.setString(1, nome)
                comunicacao.setString(2, senha)
                comunicacao.executeQuery().use { resultado ->
                    if (resultado.next()){
                        funcionario = Funcionario(id = resultado.getInt("id"),
                            nomeUsuario = nome,
                            senha = resultado.getString("senha"),
                            nomeCompleto = resultado.getString("nomeCompleto"),
                            cargo = resultado.getString("cargo"),
                            email = resultado.getString("email"),
                            dataCadastro = "",
                            ativo = resultado.getBoolean("ativo"))
                    }
                }
            }
        }
    } catch (e: Throwable){
        Log.e("Erro ao conectar", e.message.toString())
    }
    return@withContext funcionario
}

suspend fun informacaoFuncionario(id: Int): Funcionario = withContext(Dispatchers.IO){
    lateinit var funcionario: Funcionario
    try {
        conectar()?.use { conexao ->
            val consulta = "SELECT * FROM Funcionario WHERE id = ?"
            conexao.prepareStatement(consulta).use { comunicacao ->
                comunicacao.setInt(1, id)
                comunicacao.executeQuery().use { resultado ->
                    if (resultado.next()) {
                        funcionario = Funcionario(
                            id = resultado.getInt("id"),
                            nomeUsuario = resultado.getString("nomeUsuario"),
                            senha = resultado.getString("senha"),
                            nomeCompleto = resultado.getString("nomeCompleto"),
                            cargo = resultado.getString("cargo"),
                            email = resultado.getString("email"),
                            dataCadastro = "",
                            ativo = resultado.getBoolean("ativo")
                        )
                    }
                }
            }
        }
    }
    catch (e: Throwable){
        Log.e("Erro ao conectar", e.message.toString())
    }
    return@withContext  funcionario
}