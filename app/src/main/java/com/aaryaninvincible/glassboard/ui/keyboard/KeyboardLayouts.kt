package com.aaryaninvincible.glassboard.ui.keyboard

internal val ACCENT_OPTIONS: Map<Char, List<String>> =
  mapOf(
    'a' to listOf("à", "á", "â", "ä", "ã", "å"),
    'e' to listOf("é", "è", "ê", "ë", "ē"),
    'i' to listOf("í", "ì", "î", "ï", "ī"),
    'o' to listOf("ó", "ò", "ô", "ö", "õ", "ø"),
    'u' to listOf("ú", "ù", "û", "ü", "ū"),
    'n' to listOf("ñ", "ń"),
    'c' to listOf("ç", "ć", "č"),
    'y' to listOf("ý", "ÿ"),
    's' to listOf("ß", "ś", "š"),
    'z' to listOf("ž", "ź", "ż"),
    'l' to listOf("ł"),
    'r' to listOf("ř"),
    't' to listOf("ť"),
    'g' to listOf("ğ"),
  )

internal object KeyboardLayouts {
  private fun letter(ch: Char, weight: Float = 1f) =
    KeySpec(
      id = "l_$ch",
      label = ch.toString(),
      output = ch.toString(),
      kind = KeyKind.LETTER,
      altLabels = ACCENT_OPTIONS[ch].orEmpty(),
      weight = weight,
      isLetter = true,
    )

  private fun languageLetter(ch: String, code: String, accents: Map<Char, List<String>>): KeySpec {
    val alt = accents[ch.firstOrNull()] ?: if (code == "en") ACCENT_OPTIONS[ch.firstOrNull()].orEmpty() else emptyList()
    return KeySpec(
      id = "l_${code}_$ch",
      label = ch,
      output = ch,
      kind = KeyKind.LETTER,
      altLabels = alt,
      weight = 1f,
      isLetter = true,
    )
  }

  private fun number(ch: String, weight: Float = 1f) =
    KeySpec(id = "n_$ch", label = ch, output = ch, kind = KeyKind.NUMBER, weight = weight)

  private fun symbol(ch: String, weight: Float = 1f, idSuffix: String = ch) =
    KeySpec(id = "s_$idSuffix", label = ch, output = ch, kind = KeyKind.SYMBOL, weight = weight)

  val shiftKey =
    KeySpec(id = "shift", label = "Shift", special = SpecialKey.SHIFT, kind = KeyKind.SHIFT, icon = GbIcon.SHIFT, weight = 1.5f)

  val backspaceKey =
    KeySpec(id = "backspace", label = "Backspace", special = SpecialKey.BACKSPACE, kind = KeyKind.BACKSPACE, icon = GbIcon.BACKSPACE, weight = 1.5f)

  val enterKey =
    KeySpec(id = "enter", label = "Enter", special = SpecialKey.ENTER, kind = KeyKind.ENTER, icon = GbIcon.ENTER, weight = 1.55f)

  val spaceKey =
    KeySpec(id = "space", label = "Glassboard", special = SpecialKey.SPACE, kind = KeyKind.SPACE, weight = 4.85f)

  val commaKey =
    KeySpec(id = "comma", label = ",", special = SpecialKey.COMMA, kind = KeyKind.FUNCTION, weight = 0.95f)

  val periodKey =
    KeySpec(id = "period", label = ".", special = SpecialKey.PERIOD, kind = KeyKind.FUNCTION, weight = 0.95f)

  val toSymbolsKey =
    KeySpec(id = "to_symbols", label = "?123", special = SpecialKey.TO_SYMBOLS, kind = KeyKind.FUNCTION, weight = 1.5f)

  val toSymbols2Key =
    KeySpec(id = "to_symbols_2", label = "=\\<", special = SpecialKey.TO_SYMBOLS_2, kind = KeyKind.FUNCTION, weight = 1.5f)

  fun abcKey(weight: Float = 1.5f) =
    KeySpec(id = "to_letters", label = "ABC", special = SpecialKey.TO_LETTERS, kind = KeyKind.FUNCTION, weight = weight)

  fun backspace(weight: Float = 1.5f) = backspaceKey.copy(weight = weight)

  fun enter(weight: Float = 1.55f) = enterKey.copy(weight = weight)

  fun space(weight: Float = 4.85f) = spaceKey.copy(weight = weight)

  val emojiKey =
    KeySpec(id = "emoji_key", label = "Emoji", special = SpecialKey.EMOJI, kind = KeyKind.FUNCTION, icon = GbIcon.EMOJI, weight = 1.05f)

  val alphaRows: List<KeyRow> =
    listOf(
      KeyRow(listOf(letter('q'), letter('w'), letter('e'), letter('r'), letter('t'), letter('y'), letter('u'), letter('i'), letter('o'), letter('p'))),
      KeyRow(
        listOf(letter('a'), letter('s'), letter('d'), letter('f'), letter('g'), letter('h'), letter('j'), letter('k'), letter('l')),
        horizontalInsetDp = 15f,
      ),
      KeyRow(listOf(shiftKey, letter('z'), letter('x'), letter('c'), letter('v'), letter('b'), letter('n'), letter('m'), backspaceKey)),
      KeyRow(listOf(toSymbolsKey, commaKey, spaceKey, periodKey, enterKey)),
    )

  val symbolRows: List<KeyRow> =
    listOf(
      KeyRow(listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map { number(it) }),
      KeyRow(
        listOf("@", "#", "$", "%", "&", "-", "+", "(", ")").map { symbol(it) } + symbol("/"),
        horizontalInsetDp = 10f,
      ),
      KeyRow(
        listOf(toSymbols2Key) +
          listOf("*", "\"", "'", ":", ";", "!", "?", "~").map { symbol(it) } +
          backspaceKey,
      ),
      KeyRow(listOf(abcKey(), commaKey, spaceKey, periodKey, enterKey)),
    )

  val symbolRows2: List<KeyRow> =
    listOf(
      KeyRow(listOf("~", "`", "|", "•", "√", "π", "÷", "×", "§", "∆").mapIndexed { i, s -> symbol(s, idSuffix = "x$i") }),
      KeyRow(listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\").mapIndexed { i, s -> symbol(s, idSuffix = "y$i") }),
      KeyRow(
        listOf(toSymbolsKey.copy(id = "to_numbers", label = "123")) +
          listOf("©", "®", "™", "✓", "♥", "★", "☆").mapIndexed { i, s -> symbol(s, idSuffix = "z$i") } +
          backspaceKey,
      ),
      KeyRow(listOf(abcKey(), commaKey, spaceKey, periodKey, enterKey)),
    )

  /** Letter rows for a language, or the default English QWERTY rows when it has no custom layout. */
  fun letterRows(language: Int): List<KeyRow> {
    val spec = Languages.get(language)
    if (spec.rows.size < 3) return alphaRows
    val top = spec.rows[0].map { languageLetter(it, spec.code, spec.accents) }
    val middle = spec.rows[1].map { languageLetter(it, spec.code, spec.accents) }
    val bottom = listOf(shiftKey) + spec.rows[2].map { languageLetter(it, spec.code, spec.accents) } + listOf(backspaceKey)
    return listOf(
      KeyRow(top),
      KeyRow(middle, horizontalInsetDp = if (middle.size >= 10) 4f else 15f),
      KeyRow(bottom),
      KeyRow(listOf(toSymbolsKey, commaKey, spaceKey, periodKey, enterKey)),
    )
  }

  fun rowsFor(panel: Panel, includeEmojiKey: Boolean = false, language: Int = 0): List<KeyRow> {
    val base =
      when (panel) {
        Panel.SYMBOLS -> symbolRows
        Panel.SYMBOLS_2 -> symbolRows2
        else -> letterRows(language)
      }
    if (!includeEmojiKey) return base
    return base.mapIndexed { index, row ->
      if (index != base.lastIndex) {
        row
      } else {
        // Insert the emoji key between the comma and space so it is always reachable.
        val keys = row.keys.toMutableList()
        val insertAt = (keys.indexOfFirst { it.special == SpecialKey.SPACE }).let { if (it < 0) keys.size else it }
        keys.add(insertAt, emojiKey)
        val narrowed = keys.map { if (it.special == SpecialKey.SPACE) it.copy(weight = (it.weight - 1.05f).coerceAtLeast(2.6f)) else it }
        KeyRow(narrowed)
      }
    }
  }
}
