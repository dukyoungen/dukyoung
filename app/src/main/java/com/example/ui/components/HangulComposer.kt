package com.example.ui.components

/**
 * Pure Kotlin Dubeolsik (두벌식) Hangul composition engine.
 * Works on any Android device/emulator regardless of whether a Korean system IME is installed.
 */
object HangulComposer {
  private val CHOSEONG =
    charArrayOf(
      'ㄱ', 'ㄲ', 'ㄴ', 'ㄷ', 'ㄸ', 'ㄹ', 'ㅁ', 'ㅂ', 'ㅃ', 'ㅅ',
      'ㅆ', 'ㅇ', 'ㅈ', 'ㅉ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ',
    )

  private val JUNGSEONG =
    charArrayOf(
      'ㅏ', 'ㅐ', 'ㅑ', 'ㅒ', 'ㅓ', 'ㅔ', 'ㅕ', 'ㅖ', 'ㅗ', 'ㅘ',
      'ㅙ', 'ㅚ', 'ㅛ', 'ㅜ', 'ㅝ', 'ㅞ', 'ㅟ', 'ㅠ', 'ㅡ', 'ㅢ',
      'ㅣ',
    )

  private val JONGSEONG =
    charArrayOf(
      '\u0000', 'ㄱ', 'ㄲ', 'ㄳ', 'ㄴ', 'ㄵ', 'ㄶ', 'ㄷ', 'ㄹ', 'ㄺ',
      'ㄻ', 'ㄼ', 'ㄽ', 'ㄾ', 'ㄿ', 'ㅀ', 'ㅁ', 'ㅂ', 'ㅄ', 'ㅅ',
      'ㅆ', 'ㅇ', 'ㅈ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ',
    )

  private val COMPLEX_VOWELS =
    mapOf(
      ('ㅗ' to 'ㅏ') to 'ㅘ',
      ('ㅗ' to 'ㅐ') to 'ㅙ',
      ('ㅗ' to 'ㅣ') to 'ㅚ',
      ('ㅜ' to 'ㅓ') to 'ㅝ',
      ('ㅜ' to 'ㅔ') to 'ㅞ',
      ('ㅜ' to 'ㅣ') to 'ㅟ',
      ('ㅡ' to 'ㅣ') to 'ㅢ',
    )

  private val SPLIT_COMPLEX_VOWELS = COMPLEX_VOWELS.entries.associate { (k, v) -> v to k }

  private val COMPLEX_FINALS =
    mapOf(
      ('ㄱ' to 'ㅅ') to 'ㄳ',
      ('ㄴ' to 'ㅈ') to 'ㄵ',
      ('ㄴ' to 'ㅎ') to 'ㄶ',
      ('ㄹ' to 'ㄱ') to 'ㄺ',
      ('ㄹ' to 'ㅁ') to 'ㄻ',
      ('ㄹ' to 'ㅂ') to 'ㄼ',
      ('ㄹ' to 'ㅅ') to 'ㄽ',
      ('ㄹ' to 'ㅌ') to 'ㄾ',
      ('ㄹ' to 'ㅍ') to 'ㄿ',
      ('ㄹ' to 'ㅎ') to 'ㅀ',
      ('ㅂ' to 'ㅅ') to 'ㅄ',
    )

  private val SPLIT_COMPLEX_FINALS = COMPLEX_FINALS.entries.associate { (k, v) -> v to k }

  private const val HANGUL_BASE = 0xAC00
  private const val HANGUL_END = 0xD7A3

  private fun isHangulSyllable(ch: Char): Boolean = ch.code in HANGUL_BASE..HANGUL_END

  private fun isConsonant(ch: Char): Boolean = CHOSEONG.indexOf(ch) >= 0

  private fun isVowel(ch: Char): Boolean = JUNGSEONG.indexOf(ch) >= 0

  private fun composeSyllable(cho: Char, jung: Char, jong: Char = '\u0000'): Char {
    val choIdx = CHOSEONG.indexOf(cho)
    val jungIdx = JUNGSEONG.indexOf(jung)
    val jongIdx = JONGSEONG.indexOf(jong)
    if (choIdx < 0 || jungIdx < 0 || jongIdx < 0) return cho
    return (HANGUL_BASE + (choIdx * 21 + jungIdx) * 28 + jongIdx).toChar()
  }

  private fun decompose(ch: Char): Triple<Char, Char, Char> {
    val offset = ch.code - HANGUL_BASE
    val choIdx = offset / (21 * 28)
    val jungIdx = (offset % (21 * 28)) / 28
    val jongIdx = offset % 28
    return Triple(CHOSEONG[choIdx], JUNGSEONG[jungIdx], JONGSEONG[jongIdx])
  }

  /**
   * Inputs a single Hangul jamo (consonant/vowel) or plain character at the end of [current].
   */
  fun inputChar(current: String, input: Char): String {
    if (!isConsonant(input) && !isVowel(input)) {
      return current + input
    }
    if (current.isEmpty()) {
      return input.toString()
    }

    val last = current.last()
    val prefix = current.dropLast(1)

    // Case 1: Last character is a standalone consonant
    if (isConsonant(last)) {
      return if (isVowel(input)) {
        prefix + composeSyllable(last, input)
      } else {
        current + input
      }
    }

    // Case 2: Last character is a standalone vowel
    if (isVowel(last)) {
      val combinedVowel = COMPLEX_VOWELS[last to input]
      return if (combinedVowel != null) {
        prefix + combinedVowel
      } else {
        current + input
      }
    }

    // Case 3: Last character is a composed Hangul syllable
    if (isHangulSyllable(last)) {
      val (cho, jung, jong) = decompose(last)

      if (isVowel(input)) {
        return if (jong == '\u0000') {
          val combinedVowel = COMPLEX_VOWELS[jung to input]
          if (combinedVowel != null) {
            prefix + composeSyllable(cho, combinedVowel)
          } else {
            current + input
          }
        } else {
          // Syllable split (도깨비불): move final consonant (or second part of complex final)
          // to become the initial consonant of the new syllable
          val splitFinal = SPLIT_COMPLEX_FINALS[jong]
          if (splitFinal != null) {
            val (stayFinal, moveCho) = splitFinal
            prefix + composeSyllable(cho, jung, stayFinal) + composeSyllable(moveCho, input)
          } else {
            prefix + composeSyllable(cho, jung) + composeSyllable(jong, input)
          }
        }
      }

      // Consonant input onto composed syllable
      return if (jong == '\u0000') {
        if (JONGSEONG.indexOf(input) > 0) {
          prefix + composeSyllable(cho, jung, input)
        } else {
          current + input
        }
      } else {
        val combinedFinal = COMPLEX_FINALS[jong to input]
        if (combinedFinal != null) {
          prefix + composeSyllable(cho, jung, combinedFinal)
        } else {
          current + input
        }
      }
    }

    return current + input
  }

  /**
   * Deletes one Hangul jamo step from the end of [current] if the last char is a Hangul syllable,
   * otherwise removes the last character.
   */
  fun backspace(current: String): String {
    if (current.isEmpty()) return ""
    val last = current.last()
    val prefix = current.dropLast(1)

    if (isHangulSyllable(last)) {
      val (cho, jung, jong) = decompose(last)
      return when {
        jong != '\u0000' -> {
          val splitFinal = SPLIT_COMPLEX_FINALS[jong]
          if (splitFinal != null) {
            prefix + composeSyllable(cho, jung, splitFinal.first)
          } else {
            prefix + composeSyllable(cho, jung)
          }
        }
        SPLIT_COMPLEX_VOWELS.containsKey(jung) -> {
          val baseVowel = SPLIT_COMPLEX_VOWELS.getValue(jung).first
          prefix + composeSyllable(cho, baseVowel)
        }
        else -> prefix + cho
      }
    }

    if (isVowel(last) && SPLIT_COMPLEX_VOWELS.containsKey(last)) {
      return prefix + SPLIT_COMPLEX_VOWELS.getValue(last).first
    }

    return prefix
  }
}
