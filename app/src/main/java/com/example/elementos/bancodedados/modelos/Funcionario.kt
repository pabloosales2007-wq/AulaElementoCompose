package com.example.elementos.bancodedados.modelos

data class Funcionario(
    val id: Int,
    val nomeUsuario : String,
    val senha : String,
    val nomeCompleto : String,
    val cargo : String,
    val email : String,
    val dataCadastro : String,
    val ativo : Boolean
)
