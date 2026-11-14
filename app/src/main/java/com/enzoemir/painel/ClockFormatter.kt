package com.enzoemir.painel

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Formata hora e data em pt-BR.
 *   hora: "09:41" (24h, sempre, independente da configuração do sistema)
 *   data: "Sábado, 14 de novembro"
 *
 * java.time existe nativamente a partir da API 26 (a central é 27), sem biblioteca extra.
 */
object ClockFormatter {

    private val brazilianPortuguese: Locale = Locale.forLanguageTag("pt-BR")

    /** HH = horas de 00 a 23. */
    private val timeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("HH:mm", brazilianPortuguese)

    /** EEEE = dia da semana por extenso, d = dia, MMMM = mês por extenso. 'de' é texto literal. */
    private val dateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", brazilianPortuguese)

    fun formatTime(moment: LocalDateTime): String = moment.format(timeFormatter)

    /** O Java devolve "sábado, 14 de novembro"; deixamos só a primeira letra maiúscula. */
    fun formatDate(moment: LocalDateTime): String =
        moment.format(dateFormatter).replaceFirstChar { firstLetter -> firstLetter.titlecase(brazilianPortuguese) }
}
