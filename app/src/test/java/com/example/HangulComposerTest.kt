package com.example

import com.example.ui.components.HangulComposer
import org.junit.Assert.assertEquals
import org.junit.Test

class HangulComposerTest {
  private fun typeAll(jamos: String): String {
    var result = ""
    for (ch in jamos) {
      result = HangulComposer.inputChar(result, ch)
    }
    return result
  }

  @Test
  fun composesBasicKoreanNamesAndPlaces() {
    assertEquals("김철수", typeAll("ㄱㅣㅁㅊㅓㄹㅅㅜ"))
    assertEquals("인천항", typeAll("ㅇㅣㄴㅊㅓㄴㅎㅏㅇ"))
    assertEquals("용인 물류센터", typeAll("ㅇㅛㅇㅇㅣㄴ ㅁㅜㄹㄹㅠㅅㅔㄴㅌㅓ"))
  }

  @Test
  fun handlesSyllableSplitAndComplexVowelsAndFinals() {
    assertEquals("화성", typeAll("ㅎㅗㅏㅅㅓㅇ"))
    assertEquals("닭이", typeAll("ㄷㅏㄹㄱㅇㅣ"))
    assertEquals("안자", typeAll("ㅇㅏㄴㅈㅏ"))
    assertEquals("앉아", typeAll("ㅇㅏㄴㅈㅇㅏ"))
    assertEquals("경기82바 4120", typeAll("ㄱㅕㅇㄱㅣ82ㅂㅏ 4120"))
  }

  @Test
  fun performsJamoLevelBackspace() {
    var text = typeAll("ㄱㅣㅁ")
    assertEquals("김", text)
    text = HangulComposer.backspace(text)
    assertEquals("기", text)
    text = HangulComposer.backspace(text)
    assertEquals("ㄱ", text)
    text = HangulComposer.backspace(text)
    assertEquals("", text)

    var complex = typeAll("ㄷㅏㄹㄱ")
    assertEquals("닭", complex)
    complex = HangulComposer.backspace(complex)
    assertEquals("달", complex)
    complex = HangulComposer.backspace(complex)
    assertEquals("다", complex)
  }
}
