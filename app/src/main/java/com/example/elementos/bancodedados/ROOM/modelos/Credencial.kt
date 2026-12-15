package com.example.elementos.bancodedados.ROOM.modelos

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.PrimaryKey
import androidx.room3.Query


@Entity(tableName = "credenciais")
data class Credencial(
    @PrimaryKey val id: Int = 1,
    val usuario: String,
    val senha: ByteArray
){
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as Credencial
        return id == other.id && usuario == other.usuario &&
                senha.contentEquals(other.senha)
    }

    override fun hashCode(): Int {
        var resultado = id
        resultado = 31 * resultado + usuario.hashCode()
        resultado = 31 * resultado + senha.contentHashCode()
        return resultado
    }
}

@Dao
interface CredencialDao{
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun  salvar(credencial: Credencial)
    @Query("SELECT * FROM credenciais WHERE id = :id LIMIT 1")
    suspend fun buscarPorID(id: Int = 1): Credencial?
    @Query("DELETE FROM credenciais")
    suspend fun limpar()

}