package com.aaryaninvincible.glassboard.ui.keyboard

/**
 * A keyboard language: its Latin or native-script letter rows plus long-press accent alternatives.
 * When [rows] is empty the standard English QWERTY rows are used with [accents] layered on top.
 */
internal data class LanguageSpec(
  val code: String,
  val name: String,
  val nativeName: String,
  val rows: List<List<String>> = emptyList(),
  val accents: Map<Char, List<String>> = emptyMap(),
)

internal object Languages {
  private val FRENCH_ACCENTS: Map<Char, List<String>> =
    mapOf(
      'a' to listOf("à", "â", "ä", "æ"),
      'c' to listOf("ç"),
      'e' to listOf("é", "è", "ê", "ë"),
      'i' to listOf("î", "ï"),
      'o' to listOf("ô", "œ", "ö"),
      'u' to listOf("ù", "û", "ü"),
      'y' to listOf("ÿ"),
    )

  private val GERMAN_ACCENTS: Map<Char, List<String>> =
    mapOf(
      'a' to listOf("ä"),
      'o' to listOf("ö"),
      'u' to listOf("ü"),
      's' to listOf("ß"),
    )

  private val SPANISH_ACCENTS: Map<Char, List<String>> =
    mapOf(
      'a' to listOf("á"),
      'e' to listOf("é"),
      'i' to listOf("í"),
      'n' to listOf("ñ"),
      'o' to listOf("ó"),
      'u' to listOf("ú", "ü"),
    )

  private val PORTUGUESE_ACCENTS: Map<Char, List<String>> =
    mapOf(
      'a' to listOf("á", "à", "â", "ã"),
      'c' to listOf("ç"),
      'e' to listOf("é", "ê"),
      'i' to listOf("í"),
      'o' to listOf("ó", "ô", "õ"),
      'u' to listOf("ú", "ü"),
    )

  private val ITALIAN_ACCENTS: Map<Char, List<String>> =
    mapOf(
      'a' to listOf("à"),
      'e' to listOf("è", "é"),
      'i' to listOf("ì", "í"),
      'o' to listOf("ò", "ó"),
      'u' to listOf("ù", "ú"),
    )

  private val TURKISH_ACCENTS: Map<Char, List<String>> =
    mapOf(
      'c' to listOf("ç"),
      'g' to listOf("ğ"),
      'i' to listOf("ı", "î"),
      'o' to listOf("ö"),
      's' to listOf("ş"),
      'u' to listOf("ü"),
    )

  private val RUSSIAN_ACCENTS: Map<Char, List<String>> =
    mapOf(
      'е' to listOf("ё"),
      'ь' to listOf("ъ"),
    )

  private val HINDI_ACCENTS: Map<Char, List<String>> =
    mapOf(
      'ा' to listOf("अ", "आ", "इ", "ई", "उ", "ऊ", "ए", "ऐ", "ओ", "औ"),
      'ि' to listOf("इ", "ई"),
      'ी' to listOf("ई"),
      'ु' to listOf("उ"),
      'ू' to listOf("ऊ"),
      'े' to listOf("ए"),
      'ै' to listOf("ऐ"),
      'ो' to listOf("ओ"),
      'ौ' to listOf("औ"),
      'ॉ' to listOf("ऑ"),
      'क' to listOf("ख", "घ", "ङ"),
      'ग' to listOf("घ", "ङ"),
      'च' to listOf("छ", "झ", "ञ"),
      'ज' to listOf("झ", "ञ"),
      'त' to listOf("थ", "ट", "ठ"),
      'द' to listOf("ड", "ढ", "ण"),
      'प' to listOf("फ", "फ़"),
      'ब' to listOf("भ"),
      'स' to listOf("ष", "श"),
      'ल' to listOf("ळ"),
      'ं' to listOf("ँ", "ः"),
    )

  private fun chars(text: String): List<String> = text.map { it.toString() }

  val ALL: List<LanguageSpec> =
    listOf(
      LanguageSpec("en", "English", "English"),
      LanguageSpec("es", "Spanish", "Español", accents = SPANISH_ACCENTS),
      LanguageSpec(
        code = "fr",
        name = "French",
        nativeName = "Français",
        rows = listOf(chars("azertyuiop"), chars("qsdfghjklm"), chars("wxcvbn")),
        accents = FRENCH_ACCENTS,
      ),
      LanguageSpec(
        code = "de",
        name = "German",
        nativeName = "Deutsch",
        rows = listOf(chars("qwertzuiop"), chars("asdfghjkl"), chars("yxcvbnm")),
        accents = GERMAN_ACCENTS,
      ),
      LanguageSpec("pt", "Portuguese", "Português", accents = PORTUGUESE_ACCENTS),
      LanguageSpec("it", "Italian", "Italiano", accents = ITALIAN_ACCENTS),
      LanguageSpec(
        code = "ru",
        name = "Russian",
        nativeName = "Русский",
        rows = listOf(chars("йцукенгшщзхъ"), chars("фывапролджэ"), chars("ячсмитьбю")),
        accents = RUSSIAN_ACCENTS,
      ),
      LanguageSpec(
        code = "hi",
        name = "Hindi",
        nativeName = "हिन्दी",
        rows = listOf(chars("ौैाीूबहगदज"), chars("ोे्िुप्रकतच"), chars("ॉंमनवलसय")),
        accents = HINDI_ACCENTS,
      ),
      LanguageSpec("id", "Indonesian", "Bahasa Indonesia"),
      LanguageSpec("tr", "Turkish", "Türkçe", accents = TURKISH_ACCENTS),
    )

  fun get(index: Int): LanguageSpec = ALL.getOrElse(index) { ALL[0] }

  /** Next / previous language index, wrapping around the list. */
  fun cycle(index: Int, delta: Int = 1): Int = ((index + delta) % ALL.size + ALL.size) % ALL.size
}
