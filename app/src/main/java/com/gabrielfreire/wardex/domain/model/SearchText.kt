package com.gabrielfreire.wardex.domain.model

import java.text.Normalizer

private val Diacritics = Regex("\\p{Mn}+")

/** Texto sem acentos e em minúsculas, para a busca ignorar os dois. */
internal fun String.normalizedForSearch(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD).replace(Diacritics, "").lowercase()
