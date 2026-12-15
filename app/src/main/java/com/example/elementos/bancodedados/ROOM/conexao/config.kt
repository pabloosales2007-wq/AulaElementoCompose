package com.example.elementos.bancodedados.ROOM.conexao

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import com.example.elementos.bancodedados.ROOM.modelos.Credencial
import com.example.elementos.bancodedados.ROOM.modelos.CredencialDao

@Database(entities = [Credencial::class],
    version = 1,
    exportSchema = false
    )

abstract class BancoDeDados : RoomDatabase(){
    abstract fun credencialDao(): CredencialDao

    companion object{
        @Volatile
        private var INSTANCIA: BancoDeDados? = null
        fun obterBanco(contexto : Context): BancoDeDados{
            return INSTANCIA ?: synchronized(this){
                val instancia = Room.databaseBuilder(
                    contexto.applicationContext,
                    BancoDeDados::class.java
                    , "livraria_local.db"
                ).build()
                INSTANCIA = instancia
                instancia
            }
        }
    }
}