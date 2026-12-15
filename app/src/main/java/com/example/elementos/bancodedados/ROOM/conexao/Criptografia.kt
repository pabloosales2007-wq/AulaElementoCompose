package com.example.elementos.bancodedados.ROOM.conexao

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.nio.ByteBuffer
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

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

    fun encriptografar(texto : String): ByteArray{
        val cifra = Cipher.getInstance(TRANSFORMACAO)
        cifra.init(Cipher.ENCRYPT_MODE, obterOuCriarChave())
        val vetor = cifra.iv
        val textoCifrado = cifra.doFinal(texto.toByteArray(Charsets.UTF_8))
        return ByteBuffer.allocate(vetor.size + textoCifrado.size)
            .put(vetor)
            .put(textoCifrado)
            .array()
    }
    fun descriptografar (textoCifrado : ByteArray) : String {
        require(textoCifrado.size > GCM_VETOR_TAMANHO) {"ENTRADA DO TEXTO INVALIDA."}
        val buffer = ByteBuffer.wrap(textoCifrado)
        val vetor = ByteArray(GCM_VETOR_TAMANHO).apply { buffer.get(this) }
        val cifraDoTexto = ByteArray(buffer.remaining()).apply { buffer.get(this) }

        val cifra = Cipher.getInstance(TRANSFORMACAO)
        val  especificacao = GCMParameterSpec(GCM_TAG_TAMANHO, vetor)

        cifra.init(Cipher.DECRYPT_MODE, obterOuCriarChave(), especificacao)

        val descriptografarEmBytes = cifra.doFinal(cifraDoTexto)
        return String(descriptografarEmBytes, Charsets.UTF_8)
    }
}