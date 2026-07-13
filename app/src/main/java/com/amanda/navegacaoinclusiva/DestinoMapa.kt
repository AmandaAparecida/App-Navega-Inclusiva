package com.amanda.navegacaoinclusiva

enum class DestinoMapa(
    val nome: String,
    val latitude: Double,
    val longitude: Double
) {
    BANHEIROS("Banheiros", -23.550520, -46.633308),
    BIBLIOTECA("Biblioteca", -23.551000, -46.632800),
    SECRETARIA("Secretaria", -23.550100, -46.634000),
    CANTINA("Cantina", -23.551200, -46.633500);

    companion object {
        fun fromNome(nome: String): DestinoMapa? =
            entries.find { it.nome.equals(nome, ignoreCase = true) }

        fun centroCampus(): Pair<Double, Double> {
            val latMedia = entries.map { it.latitude }.average()
            val lonMedia = entries.map { it.longitude }.average()
            return latMedia to lonMedia
        }
    }
}
