package br.com.maignardi.indicacoes.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class StatementDto(
    val id: String,
    val name: String,
    val product: String,
    val channel: String,
    val paymentMethod: String,
    val amount: Double,
    val status: String,
    val createdAt: String,
)
