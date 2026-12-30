package com.aaryaninvincible.glassboard.ui.keyboard

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import com.aaryaninvincible.glassboard.R

/**
 * Offline key-sound engine. Pack 0 delegates to the system keypress effect; the other packs play
 * tiny single-keystroke WAV samples bundled in res/raw (real switch recordings from
 * casper.tw/sound-effects/keyboard-typing plus a few synthetic FX — no downloads, no network).
 * Mechanical switch packs also carry dedicated space-bar and Enter samples.
 */
class KeySoundPlayer(context: Context) {
  private val appContext = context.applicationContext
  private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
  private val pool: SoundPool =
    SoundPool.Builder()
      .setMaxStreams(6)
      .setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
          .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
          .build()
      )
      .build()

  /** Sample ids indexed by pack id; published once loaded so [play] never blocks the main thread. */
  private class Bank(val keys: IntArray, val heavy: IntArray, val enter: IntArray)

  @Volatile private var bank: Bank? = null

  // Load each WAV once, including the shared switch space-bar and Enter recordings.
  private val loader: Thread =
    Thread({
      runCatching {
        val loaded = mutableMapOf(0 to 0)
        fun load(resources: IntArray) = IntArray(PACK_COUNT) { pack ->
          val resource = resources[pack]
          loaded.getOrPut(resource) { pool.load(appContext, resource, 1) }
        }
        bank = Bank(load(KEY_RES), load(HEAVY_RES), load(ENTER_RES))
      }
    }, "glassboard-sound-load").apply {
      isDaemon = true
      priority = Thread.NORM_PRIORITY - 1
      start()
    }

  fun play(
    pack: Int,
    mechanicalTheme: Boolean,
    heavyKey: Boolean = false,
    enterKey: Boolean = false,
    wizardTheme: Boolean = false,
  ) {
    val effective =
      when {
        pack != PACK_SYSTEM -> pack
        mechanicalTheme -> PACK_BLUE
        wizardTheme -> PACK_MAGIC
        else -> PACK_SYSTEM
      }
    runCatching {
      if (effective == PACK_SYSTEM) {
        audioManager.playSoundEffect(
          when {
            enterKey -> AudioManager.FX_KEYPRESS_RETURN
            heavyKey -> AudioManager.FX_KEYPRESS_SPACEBAR
            else -> AudioManager.FX_KEYPRESS_STANDARD
          },
          0.45f,
        )
        return
      }
      val samples = bank ?: return
      if (effective !in 1 until PACK_COUNT) return
      val id =
        (if (enterKey) samples.enter[effective] else 0).takeIf { it > 0 }
          ?: (if (heavyKey) samples.heavy[effective] else 0).takeIf { it > 0 }
          ?: samples.keys[effective].takeIf { it > 0 }
          ?: return
      val gain = if (pack == PACK_BLUE && mechanicalTheme) 0.74f else 0.78f
      pool.play(id, gain, gain, 1, 0, 1f)
    }
  }

  fun release() {
    runCatching { pool.release() }
  }

  companion object {
    // Index == pack id (0 = System, handled by AudioManager).
    private val KEY_RES =
      intArrayOf(
        0, R.raw.snd_blue, R.raw.snd_brown, R.raw.snd_red, R.raw.snd_black, R.raw.snd_thock, R.raw.snd_membrane,
        R.raw.snd_oldpc, R.raw.snd_chiclet, R.raw.snd_phone, R.raw.snd_mech, R.raw.snd_soft, R.raw.snd_metal,
        R.raw.snd_deep, R.raw.snd_shallow, R.raw.snd_typewriter, R.raw.snd_pop, R.raw.snd_laser, R.raw.snd_click,
        R.raw.snd_magic_key, R.raw.snd_droplet_key, R.raw.snd_crystal_key, R.raw.snd_bamboo_key, R.raw.snd_velvet_key,
      )
    // Packs 1..8 are real switch runs, so space bar and Enter get their own heavier recordings.
    private val HEAVY_RES =
      intArrayOf(0) + IntArray(8) { R.raw.snd_space } + IntArray(10) { 0 } + intArrayOf(
        R.raw.snd_magic_space, R.raw.snd_droplet_space, R.raw.snd_crystal_space, R.raw.snd_bamboo_space, R.raw.snd_velvet_space,
      )
    private val ENTER_RES =
      intArrayOf(0) + IntArray(8) { R.raw.snd_enter } + IntArray(10) { 0 } + intArrayOf(
        R.raw.snd_magic_enter, R.raw.snd_droplet_enter, R.raw.snd_crystal_enter, R.raw.snd_bamboo_enter, R.raw.snd_velvet_enter,
      )

    const val PACK_SYSTEM = 0
    const val PACK_BLUE = 1
    const val PACK_BROWN = 2
    const val PACK_RED = 3
    const val PACK_BLACK = 4
    const val PACK_THOCK = 5
    const val PACK_MEMBRANE = 6
    const val PACK_OLDPC = 7
    const val PACK_CHICLET = 8
    const val PACK_PHONE = 9
    const val PACK_MECH = 10
    const val PACK_SOFT = 11
    const val PACK_METAL = 12
    const val PACK_DEEP = 13
    const val PACK_SHALLOW = 14
    const val PACK_TYPEWRITER = 15
    const val PACK_POP = 16
    const val PACK_LASER = 17
    const val PACK_CLICK = 18
    const val PACK_MAGIC = 19

    const val PACK_DROPLET = 20
    const val PACK_CRYSTAL = 21
    const val PACK_BAMBOO = 22
    const val PACK_VELVET = 23

    const val PACK_COUNT = 24

    /** Display metadata for every pack; list index == pack id. */
    val PACKS: List<SoundPack> =
      listOf(
        SoundPack(PACK_SYSTEM, "System", "Android default"),
        SoundPack(PACK_BLUE, "Blue clicky", "Clicky · sharp bump"),
        SoundPack(PACK_BROWN, "Brown tactile", "Tactile · soft bump"),
        SoundPack(PACK_RED, "Red linear", "Linear · smooth"),
        SoundPack(PACK_BLACK, "Black linear", "Linear · heavy"),
        SoundPack(PACK_THOCK, "Thocky creamy", "Custom · deep thock"),
        SoundPack(PACK_MEMBRANE, "Membrane", "Rubber dome"),
        SoundPack(PACK_OLDPC, "Old PC clunky", "Retro · loud clack"),
        SoundPack(PACK_CHICLET, "Chiclet laptop", "Low-profile keys"),
        SoundPack(PACK_PHONE, "Phone soft tap", "Glass · subtle"),
        SoundPack(PACK_MECH, "Mechanical crisp", "Short real click"),
        SoundPack(PACK_SOFT, "Soft press", "Quiet tap"),
        SoundPack(PACK_METAL, "Metallic click", "Steel ping"),
        SoundPack(PACK_DEEP, "Deep thud", "Low thump"),
        SoundPack(PACK_SHALLOW, "Shallow click", "Light tick"),
        SoundPack(PACK_TYPEWRITER, "Typewriter", "Classic keys"),
        SoundPack(PACK_POP, "Bubble pop", "Playful"),
        SoundPack(PACK_LASER, "Laser zap", "Sci-fi"),
        SoundPack(PACK_CLICK, "UI click", "Minimal"),
        SoundPack(PACK_MAGIC, "Wizarding chimes", "Magic bells · spell flourish"),
        SoundPack(PACK_DROPLET, "Droplet", "Water · rising plip"),
        SoundPack(PACK_CRYSTAL, "Crystal", "Glass · bright clink"),
        SoundPack(PACK_BAMBOO, "Bamboo", "Wood · hollow knock"),
        SoundPack(PACK_VELVET, "Velvet", "Quiet · cushioned tap"),
      )

    val PACK_NAMES: List<String> = PACKS.map { it.name }

    /** Packs recorded from real keyboards (they carry space-bar and Enter samples too). */
    val REAL_SWITCH_PACKS: Set<Int> =
      setOf(PACK_BLUE, PACK_BROWN, PACK_RED, PACK_BLACK, PACK_THOCK, PACK_MEMBRANE, PACK_OLDPC, PACK_CHICLET, PACK_PHONE, PACK_MECH)
  }
}

data class SoundPack(val id: Int, val name: String, val note: String)
