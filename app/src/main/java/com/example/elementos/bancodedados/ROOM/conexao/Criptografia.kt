package com.example.elementos.bancodedados.ROOM.conexao

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

object Criptografia {
        private const val ARMAZENAR_CHAVES = "AndroidKeyStore"
    private const val APELIDO_DA_CHAVE = "Credencial_livraria_aes_chave"
    private const val TRANSFORMACAO = "AES/GCM/NoPadding"
    private const val GCM_VETOR_TAMANHO = 12
    private const val GCM_TAG_TAMANHO = 128

    private fun obterOuCriarChave() : SecretKey{
        val chaveArmazenada = KeyStore.getInstance(ARMAZENAR_CHAVES).apply {
            load { null }
        }
        val entradaExistente = chaveArmazenada.getEntry(APELIDO_DA_CHAVE, null) as?
                KeyStore.SecretKeyEntry
        if (entradaExistente != null) {
            return entradaExistente.secretKey
        }
        val  geradorChave = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ARMAZENAR_CHAVES
        )
        val especificacoes = KeyGenParameterSpec.Builder(APELIDO_DA_CHAVE,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .build()
        geradorChave.init(especificacoes)
        return geradorChave.generateKey()
    }
}