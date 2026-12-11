/*
 * Copyright 2026 agwlvssainokuni
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cherry.pnamegen.core.translate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RomajiConverterTest {

    private final RomajiConverter converter = new RomajiConverter();

    @Test
    void convertsHiraganaToHepburnRomaji() {
        assertEquals("satou", converter.toRomaji("さとう"));
    }

    @Test
    void convertsKanjiViaEstimatedReading() {
        assertEquals("kensaku", converter.toRomaji("検索"));
    }

    @ParameterizedTest
    @CsvSource({
            "ファイル, fairu",
            "フォーム, foomu",
            "ウィンドウ, windou",
            "ウェブ, webu",
            "ヴァイオリン, vaiorin",
            "ディスク, disuku",
            "パーティー, paatii",
            "チェック, chekku",
            "シェア, shea",
            "ジェット, jetto",
            "ツァー, tsaa",
            "クォーツ, kwootsu",
    })
    void convertsForeignSoundsWrittenWithSmallKana(String katakana, String expected) {
        assertEquals(expected, converter.toRomaji(katakana));
    }

    @Test
    void geminateConsonantBeforeChIsWrittenAsT() {
        assertEquals("matchi", converter.toRomaji("マッチ"));
        assertEquals("kitchin", converter.toRomaji("キッチン"));
    }

    @Test
    void lonelySmallKanaIsNotDropped() {
        assertEquals("a", converter.toRomaji("ァ"));
        assertEquals("yu", converter.toRomaji("ュ"));
    }

    @Test
    void normalizesHalfWidthKatakanaBeforeConversion() {
        assertEquals("kana", converter.toRomaji("ｶﾅ"));
        assertEquals("gaido", converter.toRomaji("ｶﾞｲﾄﾞ"));
    }

    @Test
    void convertsKanjiWithIterationMark() {
        assertEquals("sasaki", converter.toRomaji("佐々木"));
    }

    @Test
    void convertsMultiKanjiWordViaEstimatedReading() {
        assertEquals("toukyouto", converter.toRomaji("東京都"));
    }
}
