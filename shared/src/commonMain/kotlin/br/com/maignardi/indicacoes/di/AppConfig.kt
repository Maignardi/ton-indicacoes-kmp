package br.com.maignardi.indicacoes.di

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

data class AppConfig(
    val referenceDate: LocalDate = LocalDate(2026, 3, 12),
    val timeZone: TimeZone = TimeZone.of("America/Sao_Paulo"),
)
