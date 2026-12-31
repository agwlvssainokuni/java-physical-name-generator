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

package cherry.pnamegen.core;

import java.util.List;

/**
 * 論理名1つの変換結果と、その内訳({@link PhysicalNameConverter#convertWithDetails}の戻り値)。
 *
 * @param input  変換対象の論理名
 * @param output 変換後の物理名({@link PhysicalNameConverter#convert}の戻り値と同じ)
 * @param parts  論理名を分割した各部分(論理名での出現順)。物理名に含めない空白・記号・助詞・助動詞は含まない
 */
public record ConversionResult(String input, String output, List<Part> parts) {

    public ConversionResult {
        parts = List.copyOf(parts);
    }

    /**
     * 辞書に登録されていない日本語の語({@link Origin#ROMAJI})を、出現順に重複なく返す。読みを推定できず、
     * 物理名に現れない語(例: {@code 𠮷})も含む。辞書にない英数字は、訳語を必要としないため含まない。
     *
     * <p>
     * 語の分け方は形態素解析による推定であり、辞書に登録する単位として適切とは限らない
     * (例: 辞書に{@code 時間}のみがある場合、{@code 時間帯}では{@code 帯}が未登録語になる)。
     */
    public List<String> unregisteredTerms() {
        return parts.stream()
                .filter(part -> part.origin() == Origin.ROMAJI)
                .map(Part::text)
                .distinct()
                .toList();
    }

    /**
     * 論理名を分割した1つの部分。
     *
     * @param text   この部分の表記。{@link Origin#ROMAJI}の場合はNFKC正規化後の表記
     *               (例: 半角カタカナは全角カタカナになる)、それ以外は論理名での表記のまま
     * @param words  この部分から得られた単語列(ケーススタイルを適用する前の表記)。単語が得られない場合は空
     * @param origin 単語の由来
     */
    public record Part(String text, List<String> words, Origin origin) {

        public Part {
            words = List.copyOf(words);
        }
    }

    /**
     * 単語の由来。
     */
    public enum Origin {

        /** 辞書にヒットし、その英語表記を採用した。 */
        DICTIONARY,

        /** 辞書にない日本語の1語を、読みを推定してローマ字に変換した。読みを推定できない場合、単語は空になる。 */
        ROMAJI,

        /** 辞書にない英数字(日本語以外の文字)を、ASCII英数字に揃えた。 */
        ALPHANUMERIC
    }
}
