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

package cherry.pnamegen.core.segment;

import cherry.pnamegen.core.dictionary.DictionaryEntry;

/**
 * 入力文字列から分割された1つの部分。辞書との照合結果と文字種によって3種類に分かれる。
 */
public sealed interface Segment {

    /**
     * 分割された部分文字列(元の表記のまま)。
     */
    String text();

    /**
     * 辞書にヒットした部分。
     *
     * @param text  分割された部分文字列(元の表記のまま)
     * @param entry ヒットした辞書エントリ
     */
    record Matched(String text, DictionaryEntry entry) implements Segment {
    }

    /**
     * 辞書にヒットしなかった、日本語(ひらがな・カタカナ・漢字)の連続。
     *
     * @param text 分割された部分文字列(元の表記のまま)
     */
    record Japanese(String text) implements Segment {
    }

    /**
     * 辞書にヒットしなかった、日本語以外の英数字(全角・半角)の連続。
     *
     * @param text 分割された部分文字列(元の表記のまま)
     */
    record Other(String text) implements Segment {
    }
}
