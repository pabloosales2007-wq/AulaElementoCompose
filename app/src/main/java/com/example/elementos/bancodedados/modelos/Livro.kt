package com.example.elementos.bancodedados.modelos

data class Livro(
    val uid: String,
    val titulo: String,
    val genero: String,
    val autor: String,
    val editora: String,
    val isbn: Int,
    val quantidade: Int,
    val dataPublicacao: String?,
    val dataCadastro: String?,
    val imagem: String?

)
