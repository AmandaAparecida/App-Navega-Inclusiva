package com.amanda.navegacaoinclusiva.repository
import com.amanda.navegacaoinclusiva.model.Ambiente
object AmbienteRepository {

    val ambientes = listOf(

        Ambiente(
            uuid = "",
            major = 1,
            minor = 1,
            nome = "Biblioteca",
            descricao = "Biblioteca da faculdade"
        ),

        Ambiente(
            uuid = "",
            major = 1,
            minor = 2,
            nome = "Banheiro",
            descricao = "Banheiro acessível"
        )

    )
}