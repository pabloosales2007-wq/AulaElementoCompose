package com.example.elementos.bancodedados.ROOM.controlador

import com.example.elementos.bancodedados.ROOM.conexao.Criptografia
import com.example.elementos.bancodedados.ROOM.modelos.Credencial
import com.example.elementos.bancodedados.ROOM.modelos.CredencialDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun salvarCredencial(
    dao: CredencialDao,
    nomeUsuario : String,
    senhaPura : String,
) = withContext(Dispatchers.IO){
    val senhaCifrada = Criptografia.encriptografar(senhaPura)
    dao.salvar(Credencial(
        id = 1,
        usuario = nomeUsuario,
        senha = senhaCifrada
    ))
}

suspend fun sairELimparCredenciais(
    dao: CredencialDao
) = withContext(Dispatchers.IO){
    dao.limpar()
}

suspend fun lerSenhaDescriptografada(
    dao : CredencialDao
): String? = withContext(Dispatchers.IO){
    val  registro = dao.buscarPorID(1) ?: return@withContext null
    Criptografia.descriptografar(registro.senha)
}