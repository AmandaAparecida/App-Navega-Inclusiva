package com.amanda.navegacaoinclusiva.model

data class Ambiente(
    val uuid: String,
    val major: Int,
    val minor: Int,
    val nome: String,
    val descricao: String
)