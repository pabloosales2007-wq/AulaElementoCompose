package com.example.elementos.bancodedados.controlador

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import com.example.elementos.bancodedados.conexao.conexaocomobancodedado.conectar
import com.example.elementos.bancodedados.modelos.Livro
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun ListaLivros(): List<Livro> = withContext(Dispatchers.IO){
    val listaLivro = mutableListOf<Livro>() //Criamos a lista de elementos
    try {
        val conexao = conectar() // faz a conexao com o bando
        conexao?.use { comunicao ->
            val consulta = """
               SELECT uid, titulo, genero, autor, editora, ISBN, quantidade,
                CONVERT(VARCHAR, dataPublicacao, 120) AS dataPublicacao,
                CONVERT(VARCHAR, dataCadastro, 120) AS dataCadastro,
                imagem
                FROM Livros
            """
            comunicao.prepareStatement(consulta).use { declaracao ->
                declaracao.executeQuery().use { resultados ->
                    while (resultados.next())
                        try {
                            val livro = Livro(
                                resultados.getString("uid"),
                                resultados.getString("titulo"),
                                resultados.getString("autor"),
                                resultados.getString("editora"),
                                resultados.getInt("ISBN"),
                                resultados.getInt("quantidade"),
                                resultados.getString("dataPublicacao"),
                                resultados.getString("dataCadastro"),
                                resultados.getString("imagem")
                            )
                            listaLivro.add(livro)
                        }catch (e: Exception) {
                            Log.e("ERRO BANCO", "Erro ao buscar livros", e)
                            throw e

                        }

                }

            }
        }
    }catch (e: Exception) {
        Log.e("Erro de conexao", "Aconteceu um erro de conexão com essa mensagem:\n${e.message}")
    }
    return@withContext listaLivro //retornamos com os elementos

}