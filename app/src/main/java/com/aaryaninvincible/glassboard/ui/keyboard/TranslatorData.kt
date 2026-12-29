package com.aaryaninvincible.glassboard.ui.keyboard

import java.util.Locale

/**
 * Bundled offline phrasebook and word list covering all ten keyboard languages:
 * English, Spanish, French, German, Portuguese, Italian, Russian, Hindi, Indonesian, Turkish.
 * Translation works phrase-first, then greedily word-by-word; unknown words are left untouched.
 */
object TranslatorData {
  /** Display names in the same order as [LanguageSpec] / the `language` setting. */
  val LANGUAGE_NAMES: List<String> = Languages.ALL.map { it.name }

  // Columns: en|es|fr|de|pt|it|ru|hi|id|tr
  private const val RAW =
    "hello|hola|bonjour|hallo|olá|ciao|привет|नमस्ते|halo|merhaba\n" +
      "hi|hola|salut|hi|oi|ciao|привет|हाय|hai|selam\n" +
      "good morning|buenos días|bonjour|guten Morgen|bom dia|buongiorno|доброе утро|सुप्रभात|selamat pagi|günaydın\n" +
      "good afternoon|buenas tardes|bon après-midi|guten Tag|boa tarde|buon pomeriggio|добрый день|शुभ दोपहर|selamat siang|iyi günler\n" +
      "good evening|buenas tardes|bonsoir|guten Abend|boa noite|buonasera|добрый вечер|शुभ संध्या|selamat malam|iyi akşamlar\n" +
      "good night|buenas noches|bonne nuit|gute Nacht|boa noite|buonanotte|спокойной ночи|शुभ रात्रि|selamat malam|iyi geceler\n" +
      "thank you|gracias|merci|danke|obrigado|grazie|спасибо|धन्यवाद|terima kasih|teşekkürler\n" +
      "please|por favor|s'il vous plaît|bitte|por favor|per favore|пожалуйста|कृपया|tolong|lütfen\n" +
      "sorry|lo siento|désolé|entschuldigung|desculpe|scusa|извините|माफ़ करना|maaf|üzgünüm\n" +
      "excuse me|perdón|excusez-moi|entschuldige|com licença|scusi|извините|सुनिए|permisi|affedersiniz\n" +
      "yes|sí|oui|ja|sim|sì|да|हाँ|ya|evet\n" +
      "no|no|non|nein|não|no|нет|नहीं|tidak|hayır\n" +
      "goodbye|adiós|au revoir|auf Wiedersehen|adeus|arrivederci|до свидания|अलविदा|selamat tinggal|hoşça kal\n" +
      "see you later|hasta luego|à tout à l'heure|bis später|até logo|a dopo|до встречи|फिर मिलेंगे|sampai jumpa|görüşürüz\n" +
      "how are you|¿cómo estás?|comment ça va|wie geht es dir|como vai você|come stai|как дела|आप कैसे हैं|apa kabar|nasılsın\n" +
      "fine|bien|bien|gut|bem|bene|хорошо|अच्छा|baik|iyi\n" +
      "what|qué|quoi|was|o que|cosa|что|क्या|apa|ne\n" +
      "who|quién|qui|wer|quem|chi|кто|कौन|siapa|kim\n" +
      "where|dónde|où|wo|onde|dove|где|कहाँ|di mana|nerede\n" +
      "when|cuándo|quand|wann|quando|quando|когда|कब|kapan|ne zaman\n" +
      "why|por qué|pourquoi|warum|por que|perché|почему|क्यों|mengapa|neden\n" +
      "how|cómo|comment|wie|como|come|как|कैसे|bagaimana|nasıl\n" +
      "where is|dónde está|où est|wo ist|onde está|dov'è|где находится|कहाँ है|di mana|nerede\n" +
      "how much|cuánto|combien|wie viel|quanto|quanto|сколько|कितना|berapa|ne kadar\n" +
      "water|agua|eau|Wasser|água|acqua|вода|पानी|air|su\n" +
      "food|comida|nourriture|Essen|comida|cibo|еда|खाना|makanan|yemek\n" +
      "coffee|café|café|Kaffee|café|caffè|кофе|कॉफ़ी|kopi|kahve\n" +
      "tea|té|thé|Tee|chá|tè|чай|चाय|teh|çay\n" +
      "milk|leche|lait|Milch|leite|latte|молоко|दूध|susu|süt\n" +
      "bread|pan|pain|Brot|pão|pane|хлеб|रोटी|roti|ekmek\n" +
      "fruit|fruta|fruit|Obst|fruta|frutta|фрукт|फल|buah|meyve\n" +
      "love|amor|amour|Liebe|amor|amore|любовь|प्यार|cinta|aşk\n" +
      "i love you|te quiero|je t'aime|ich liebe dich|eu te amo|ti amo|я тебя люблю|मैं तुमसे प्यार करता हूँ|aku cinta kamu|seni seviyorum\n" +
      "friend|amigo|ami|Freund|amigo|amico|друг|दोस्त|teman|arkadaş\n" +
      "home|hogar|maison|Zuhause|casa|casa|дом|घर|rumah|ev\n" +
      "family|familia|famille|Familie|família|famiglia|семья|परिवार|keluarga|aile\n" +
      "time|tiempo|temps|Zeit|tempo|tempo|время|समय|waktu|zaman\n" +
      "day|día|jour|Tag|dia|giorno|день|दिन|hari|gün\n" +
      "morning|mañana|matin|Morgen|manhã|mattina|утро|सुबह|pagi|sabah\n" +
      "evening|tarde|soir|Abend|tarde|sera|вечер|शाम|sore|akşam\n" +
      "night|noche|nuit|Nacht|noite|notte|ночь|रात|malam|gece\n" +
      "today|hoy|aujourd'hui|heute|hoje|oggi|сегодня|आज|hari ini|bugün\n" +
      "tomorrow|mañana|demain|morgen|amanhã|domani|завтра|कल|besok|yarın\n" +
      "yesterday|ayer|hier|gestern|ontem|ieri|вчера|बीता कल|kemarin|dün\n" +
      "now|ahora|maintenant|jetzt|agora|adesso|сейчас|अब|sekarang|şimdi\n" +
      "week|semana|semaine|Woche|semana|settimana|неделя|हफ़्ता|minggu|hafta\n" +
      "month|mes|mois|Monat|mês|mese|месяц|महीना|bulan|ay\n" +
      "year|año|année|Jahr|ano|anno|год|साल|tahun|yıl\n" +
      "good|bueno|bon|gut|bom|buono|хороший|अच्छा|bagus|iyi\n" +
      "bad|malo|mauvais|schlecht|mau|brutto|плохой|बुरा|buruk|kötü\n" +
      "beautiful|hermoso|beau|schön|bonito|bello|красивый|सुंदर|indah|güzel\n" +
      "big|grande|grand|groß|grande|grande|большой|बड़ा|besar|büyük\n" +
      "small|pequeño|petit|klein|pequeno|piccolo|маленький|छोटा|kecil|küçük\n" +
      "hot|caliente|chaud|heiß|quente|caldo|горячий|गरम|panas|sıcak\n" +
      "cold|frío|froid|kalt|frio|freddo|холодный|ठंडा|dingin|soğuk\n" +
      "happy|feliz|heureux|glücklich|feliz|felice|счастливый|खुश|senang|mutlu\n" +
      "sad|triste|triste|traurig|triste|triste|грустный|दुखी|sedih|üzgün\n" +
      "hungry|hambriento|affamé|hungrig|com fome|affamato|голодный|भूखा|lapar|aç\n" +
      "tired|cansado|fatigué|müde|cansado|stanco|уставший|थका हुआ|lelah|yorgun\n" +
      "open|abrir|ouvrir|öffnen|abrir|aprire|открыть|खोलना|buka|açmak\n" +
      "close|cerrar|fermer|schließen|fechar|chiudere|закрыть|बंद करना|tutup|kapatmak\n" +
      "eat|comer|manger|essen|comer|mangiare|есть|खाना|makan|yemek\n" +
      "drink|beber|boire|trinken|beber|bere|пить|पीना|minum|içmek\n" +
      "go|ir|aller|gehen|ir|andare|идти|जाना|pergi|gitmek\n" +
      "come|venir|venir|kommen|vir|venire|приходить|आना|datang|gelmek\n" +
      "see|ver|voir|sehen|ver|vedere|видеть|देखना|lihat|görmek\n" +
      "speak|hablar|parler|sprechen|falar|parlare|говорить|बोलना|bicara|konuşmak\n" +
      "listen|escuchar|écouter|hören|ouvir|ascoltare|слушать|सुनना|dengar|dinlemek\n" +
      "read|leer|lire|lesen|ler|leggere|читать|पढ़ना|baca|okumak\n" +
      "write|escribir|écrire|schreiben|escrever|scrivere|писать|लिखना|tulis|yazmak\n" +
      "help|ayuda|aide|Hilfe|ajuda|aiuto|помощь|मदद|bantuan|yardım\n" +
      "money|dinero|argent|Geld|dinheiro|denaro|деньги|पैसा|uang|para\n" +
      "work|trabajo|travail|Arbeit|trabalho|lavoro|работа|काम|kerja|iş\n" +
      "school|escuela|école|Schule|escola|scuola|школа|स्कूल|sekolah|okul\n" +
      "book|libro|livre|Buch|livro|libro|книга|किताब|buku|kitap\n" +
      "phone|teléfono|téléphone|Telefon|telefone|telefono|телефон|फ़ोन|telepon|telefon\n" +
      "message|mensaje|message|Nachricht|mensagem|messaggio|сообщение|संदेश|pesan|mesaj\n" +
      "name|nombre|nom|Name|nome|nome|имя|नाम|nama|isim\n" +
      "city|ciudad|ville|Stadt|cidade|città|город|शहर|kota|şehir\n" +
      "country|país|pays|Land|país|paese|страна|देश|negara|ülke\n" +
      "doctor|médico|médecin|Arzt|médico|medico|врач|डॉक्टर|dokter|doktor\n" +
      "hospital|hospital|hôpital|Krankenhaus|hospital|ospedale|больница|अस्पताल|rumah sakit|hastane\n" +
      "train|tren|train|Zug|trem|treno|поезд|ट्रेन|kereta|tren\n" +
      "bus|autobús|bus|Bus|ônibus|autobus|автобус|बस|bus|otobüs\n" +
      "airport|aeropuerto|aéroport|Flughafen|aeroporto|aeroporto|аэропорт|हवाई अड्डा|bandara|havalimanı\n" +
      "ticket|billete|billet|Fahrkarte|bilhete|biglietto|билет|टिकट|tiket|bilet\n" +
      "hotel|hotel|hôtel|Hotel|hotel|albergo|отель|होटल|hotel|otel\n" +
      "key|llave|clé|Schlüssel|chave|chiave|ключ|चाबी|kunci|anahtar\n" +
      "one|uno|un|eins|um|uno|один|एक|satu|bir\n" +
      "two|dos|deux|zwei|dois|due|два|दो|dua|iki\n" +
      "three|tres|trois|drei|três|tre|три|तीन|tiga|üç\n" +
      "four|cuatro|quatre|vier|quatro|quattro|четыре|चार|empat|dört\n" +
      "five|cinco|cinq|fünf|cinco|cinque|пять|पाँच|lima|beş\n" +
      "six|seis|six|sechs|seis|sei|шесть|छह|enam|altı\n" +
      "seven|siete|sept|sieben|sete|sette|семь|सात|tujuh|yedi\n" +
      "eight|ocho|huit|acht|oito|otto|восемь|आठ|delapan|sekiz\n" +
      "nine|nueve|neuf|neun|nove|nove|девять|नौ|sembilan|dokuz\n" +
      "ten|diez|dix|zehn|dez|dieci|десять|दस|sepuluh|on\n" +
      "zero|cero|zéro|null|zero|zero|ноль|शून्य|nol|sıfır\n" +
      "red|rojo|rouge|rot|vermelho|rosso|красный|लाल|merah|kırmızı\n" +
      "blue|azul|bleu|blau|azul|blu|синий|नीला|biru|mavi\n" +
      "green|verde|vert|grün|verde|verde|зелёный|हरा|hijau|yeşil\n" +
      "black|negro|noir|schwarz|preto|nero|чёрный|काला|hitam|siyah\n" +
      "white|blanco|blanc|weiß|branco|bianco|белый|सफ़ेद|putih|beyaz\n" +
      "i|yo|je|ich|eu|io|я|मैं|saya|ben\n" +
      "you|tú|tu|du|você|tu|ты|तुम|kamu|sen\n" +
      "we|nosotros|nous|wir|nós|noi|мы|हम|kami|biz\n" +
      "he|él|il|er|ele|lui|он|वह|dia|o\n" +
      "she|ella|elle|sie|ela|lei|она|वह|dia|o\n" +
      "welcome|bienvenido|bienvenue|willkommen|bem-vindo|benvenuto|добро пожаловать|स्वागत है|selamat datang|hoş geldiniz\n" +
      "congratulations|felicidades|félicitations|glückwunsch|parabéns|congratulazioni|поздравляю|बधाई हो|selamat|tebrikler\n" +
      "happy birthday|feliz cumpleaños|joyeux anniversaire|alles Gute zum Geburtstag|feliz aniversário|buon compleanno|с днём рождения|जन्मदिन मुबारक|selamat ulang tahun|doğum günün kutlu olsun\n" +
      "no problem|no hay problema|pas de problème|kein Problem|sem problema|nessun problema|без проблем|कोई बात नहीं|tidak masalah|sorun değil\n" +
      "nice to meet you|mucho gusto|enchanté|freut mich|prazer em conhecê-lo|piacere|приятно познакомиться|आपसे मिलकर खुशी हुई|senang bertemu denganmu|tanıştığımıza memnun oldum\n" +
      "i don't understand|no entiendo|je ne comprends pas|ich verstehe nicht|eu não entendo|non capisco|я не понимаю|मुझे समझ नहीं आया|saya tidak mengerti|anlamıyorum\n" +
      "i don't know|no sé|je ne sais pas|ich weiß nicht|eu não sei|non lo so|я не знаю|मुझे नहीं पता|saya tidak tahu|bilmiyorum\n" +
      "very good|muy bien|très bien|sehr gut|muito bem|molto bene|очень хорошо|बहुत अच्छा|sangat bagus|çok iyi\n" +
      "let's go|vamos|allons-y|los geht's|vamos|andiamo|пойдём|चलो|ayo|hadi\n" +
      "good luck|buena suerte|bonne chance|viel Glück|boa sorte|buona fortuna|удачи|शुभकामनाएँ|semoga berhasil|bol şans\n" +
      "take care|cuídate|prends soin de toi|pass auf dich auf|se cuida|abbi cura di te|береги себя|अपना ख्याल रखना|jaga diri|kendine iyi bak\n"

  private val rows: List<List<String>> by lazy {
    RAW.lines().filter { it.isNotBlank() }.mapNotNull { line ->
      val cols = line.split('|')
      if (cols.size == Languages.ALL.size) cols else null
    }
  }

  private val phraseIndex: Map<Long, Map<String, String>> by lazy {
    val index = HashMap<Long, Map<String, String>>()
    for (from in Languages.ALL.indices) {
      for (to in Languages.ALL.indices) {
        if (from == to) continue
        val map = HashMap<String, String>()
        rows.forEach { row ->
          val key = row[from].trim().lowercase(Locale.ROOT)
          if (key.isNotEmpty()) map[key] = row[to]
        }
        index[from * 16L + to] = map
      }
    }
    index
  }

  private val wordsByLanguage: List<List<String>> by lazy {
    Languages.ALL.indices.map { lang ->
      rows.mapNotNull { it.getOrNull(lang)?.trim() }
        .filter { it.isNotEmpty() && !it.contains(' ') }
        .distinctBy { it.lowercase(Locale.ROOT) }
    }
  }

  /** Prefix completions for non-English layouts from the bundled phrasebook words. */
  fun suggestions(language: Int, prefix: String): List<String> {
    if (language <= 0 || language >= Languages.ALL.size) return emptyList()
    val typed = prefix.trim()
    if (typed.isEmpty()) return emptyList()
    val lower = typed.lowercase(Locale.ROOT)
    return wordsByLanguage[language]
      .filter { it.length > typed.length && it.lowercase(Locale.ROOT).startsWith(lower) }
      .sortedBy { it.length }
      .take(3)
  }

  /** True when the bundled dictionary has at least one entry for this language. */
  fun supports(language: Int): Boolean = language in Languages.ALL.indices

  /**
   * Translates [input] from language index [from] to [to] completely offline.
   * Whole phrases are matched first, then the longest phrase windows, then single words.
   * Words that are not in the bundled phrasebook are kept as typed.
   */
  fun translate(input: String, from: Int, to: Int): String {
    val text = input.trim()
    if (text.isEmpty() || from == to) return text
    if (from !in Languages.ALL.indices || to !in Languages.ALL.indices) return text
    val map = phraseIndex[from * 16L + to] ?: return text
    map[text.lowercase(Locale.ROOT)]?.let { return matchCase(it, text) }

    val tokens = text.split(Regex("\\s+"))
    val out = StringBuilder()
    var i = 0
    while (i < tokens.size) {
      var matched = false
      var span = minOf(4, tokens.size - i)
      while (span >= 1) {
        val candidate = tokens.subList(i, i + span).joinToString(" ")
        val cleaned = candidate.trim { !it.isLetterOrDigit() && it != '\'' }
        val hit = map[cleaned.lowercase(Locale.ROOT)]
        if (hit != null) {
          if (out.isNotEmpty()) out.append(' ')
          out.append(matchCase(hit, candidate))
          i += span
          matched = true
          break
        }
        span--
      }
      if (!matched) {
        if (out.isNotEmpty()) out.append(' ')
        out.append(tokens[i])
        i++
      }
    }
    return out.toString()
  }

  private fun matchCase(translation: String, source: String): String {
    val first = source.firstOrNull { it.isLetter() } ?: return translation
    return if (first.isUpperCase() && translation.isNotEmpty()) {
      translation.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
    } else {
      translation
    }
  }
}
