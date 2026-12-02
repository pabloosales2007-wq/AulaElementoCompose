package com.example.elementos.bancodedados.conexao


import com.example.elementos.BuildConfig
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.Connection
import java.sql.DriverManager

object conexaocomobancodedado {

    private const val CAMINHO = BuildConfig.URL
    private const val USUARIO = BuildConfig.USUARIO
    private const val SENHA = BuildConfig.SENHA
    suspend fun conectar(): Connection? = withContext(Dispatchers.IO){
        try {
            Class.forName("com.microsoft" +
                    ".sqlserver.jdbc" +
                    ".SQLServerDriver")
            DriverManager.getConnection(CAMINHO,USUARIO,SENHA)
        }catch (e: Exception){
            Log.e("Erro no banco", e.message,e)
            null
        }
    }




}