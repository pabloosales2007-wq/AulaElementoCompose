package com.example.elementos.bancodedados.controlador

import android.util.Log
import android.util.Log.e
import com.example.elementos.bancodedados.conexao.conexaocomobancodedado.conectar
import com.example.elementos.bancodedados.modelos.Livro
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun ListaLivros(): List<Livro> = withContext(Dispatchers.IO) {
    val listaLivro = mutableListOf<Livro>()
    try {
        val conexao = conectar()
        conexao?.use { comunicacao ->
            val consulta = """
                SELECT uid, titulo, genero, autor, editora, ISBN, quantidade,
                    CONVERT(VARCHAR, dataPublicacao, 120) AS dataPublicacao,
                    CONVERT(VARCHAR, dataCadastro, 120) AS dataCadastro,
                    imagem
                FROM Livros
            """
            comunicacao.prepareStatement(consulta).use { declaracao ->
                declaracao.executeQuery().use { resultados ->
                    while (resultados.next()) {
                        val livro = Livro(
                            resultados.getString("uid"),
                            resultados.getString("titulo"),
                            resultados.getString("genero"),
                            resultados.getString("autor"),
                            resultados.getString("editora"),
                            resultados.getInt("ISBN"),
                            resultados.getInt("quantidade"),
                            resultados.getString("dataPublicacao"),
                            resultados.getString("dataCadastro"),
                            resultados.getString("imagem")
                        )
                        listaLivro.add(livro)
                    }
                }
            }
        }
    } catch (e: Exception) {
        Log.e("ERRO BANCO", "Erro ao buscar livros: ${e.message}", e)
    }
    return@withContext listaLivro
}

suspend fun obterLivro(uid: String): Livro? = withContext(Dispatchers.IO) {
    var livro: Livro? = null
    try {
        val conexao = conectar()
        conexao?.use { comunicacao ->
            val consulta = """
                SELECT uid, titulo, genero, autor, editora, ISBN, quantidade,
                    CONVERT(VARCHAR, dataPublicacao, 120) AS dataPublicacao,
                    CONVERT(VARCHAR, dataCadastro, 120) AS dataCadastro,
                    imagem
                FROM Livros
                WHERE uid = ?
            """
            comunicacao.prepareStatement(consulta).use { declaracao ->
                declaracao.setString(1, uid)
                declaracao.executeQuery().use { resultado ->
                    if (resultado.next()) {
                        livro = Livro(
                            resultado.getString("uid"),
                            resultado.getString("titulo"),
                            resultado.getString("genero"),
                            resultado.getString("autor"),
                            resultado.getString("editora"),
                            resultado.getInt("ISBN"),
                            resultado.getInt("quantidade"),
                            resultado.getString("dataPublicacao"),
                            resultado.getString("dataCadastro"),
                            resultado.getString("imagem")
                        )
                    }
                }
            }
        }
    } catch (e: Exception) {
        Log.e("ERRO BANCO", "Erro ao obter livro: ${e.message}", e)
    }
    return@withContext livro
}

suspend fun excluirLivro(uid: String): String = withContext(Dispatchers.IO) {
    var mensagemFinal = ""

    try {
        val conexao = conectar()
        conexao?.use { comunicacao ->
            val consulta = """
                DELETE FROM Livros
                WHERE uid = ?
            """
            comunicacao.prepareStatement(consulta).use { commit ->
                commit.setString(1, uid)
                commit.executeUpdate()
                mensagemFinal = "Ok"
            }
        }
    } catch (e: Exception) {
        Log.e("Erro de consulta", e.message, e)
        mensagemFinal = e.message.toString()
    }
    return@withContext mensagemFinal
}

suspend fun atualizarLivro(livro : Livro): String = withContext(Dispatchers.IO) {
    var mensagemFinal = ""

    try {
        val conexao = conectar()
        conexao?.use { comunicacao ->
            val consulta = """
                UPDATE Livros
                SET titulo = ?, genero = ?, autor = ?, editora = ?, ISBN = ?,
                quantidade = ?, dataPublicacao = ?, dataCadastro = ?, imagem = ?
                WHERE uid = ?
            """
            comunicacao.prepareStatement(consulta).use { commit ->
                commit.setString(1, livro.titulo)
                commit.setString(2, livro.genero)
                commit.setString(3, livro.autor)
                commit.setString(4, livro.editora)
                commit.setInt(5, livro.isbn)
                commit.setInt(6, livro.quantidade)
                commit.setString(7, livro.dataPublicacao)
                commit.setString(8, livro.dataCadastro)
                commit.setString(9, livro.imagem)
                commit.setString(10, livro.uid)
                commit.executeUpdate()

            }
        }
    } catch (e: Exception) {
        Log.e("Erro de consulta", e.message, e)

    }
    return@withContext mensagemFinal
}