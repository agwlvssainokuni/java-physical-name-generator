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

import cherry.pnamegen.core.dictionary.DictionarySource;
import cherry.pnamegen.core.format.CaseFormatter;
import cherry.pnamegen.core.lookup.DictionaryHolder;
import cherry.pnamegen.core.segment.WordSegmenter;
import cherry.pnamegen.core.translate.AsciiTransliterator;
import cherry.pnamegen.core.translate.RomajiConverter;
import cherry.pnamegen.core.translate.TranslationResolver;

import java.util.List;
import java.util.stream.Stream;

/**
 * 日本語論理名から物理名を生成する、coreモジュールの変換処理の入口。辞書は{@link DictionarySource}で与える。
 * スレッドセーフであり、シングルトンとして初期化し再利用されることを想定している
 * (生成時に辞書を読み込んで索引を構築するため)。
 */
public class PhysicalNameConverter {

    private final DictionaryHolder dictionaryHolder;
    private final WordSegmenter wordSegmenter;
    private final TranslationResolver translationResolver;
    private final CaseFormatter caseFormatter;

    public PhysicalNameConverter(List<DictionarySource> dictionarySources) {
        this.dictionaryHolder = new DictionaryHolder(dictionarySources);
        this.wordSegmenter = new WordSegmenter(dictionaryHolder);
        this.translationResolver = new TranslationResolver(new RomajiConverter(), new AsciiTransliterator());
        this.caseFormatter = new CaseFormatter();
    }

    /**
     * 日本語論理名を、指定されたケーススタイルの物理名に変換する。
     *
     * <p>
     * 生成した物理名が数字で始まる場合(例: {@code 3月}→{@code 3Tsuki})や、プログラミング言語・SQLの予約語と
     * 一致する場合(例: {@code class})も、そのまま返す。識別子としての妥当性の調整は利用側で行う。
     * 論理名が記号のみの場合等、単語が得られないときは空文字列を返す。
     *
     * @param input 変換対象の論理名。空文字列の場合は空文字列を返す
     * @param style 出力する物理名のケーススタイル
     * @return 変換後の物理名
     */
    public String convert(String input, CaseStyle style) {
        return convertWithDetails(input, style).output();
    }

    /**
     * {@link #convert}と同じ変換を行い、物理名とあわせてその内訳(論理名のどの部分が、辞書・ローマ字等のどれに
     * 由来するか)を返す。辞書に登録されていない語を調べる用途に用いる
     * ({@link ConversionResult#unregisteredTerms()})。
     *
     * @param input 変換対象の論理名。空文字列の場合、物理名は空文字列、内訳は空になる
     * @param style 出力する物理名のケーススタイル
     * @return 変換結果とその内訳
     */
    public ConversionResult convertWithDetails(String input, CaseStyle style) {
        List<ConversionResult.Part> parts = translationResolver.resolve(wordSegmenter.segment(input));
        List<String> words = parts.stream().flatMap(part -> part.words().stream()).toList();
        return new ConversionResult(input, caseFormatter.format(words, style), parts);
    }

    /**
     * 論理名1つを変換し、{@code 論理名 + 区切り文字 + 物理名}の形式の1行(改行文字を含まない)にする。
     * CLI・WEB UIの一括変換の出力形式。
     *
     * @param logicalName 変換対象の論理名(改行文字を含まない1行)
     * @param style       出力する物理名のケーススタイル
     * @param delimiter   論理名と物理名の区切り文字
     * @return 変換結果の1行
     */
    public String convertLine(String logicalName, CaseStyle style, String delimiter) {
        return logicalName + delimiter + convert(logicalName, style);
    }

    /**
     * 論理名の列を、{@link #convertLine}の形式の行の列に変換する(遅延評価)。
     *
     * @param logicalNames 変換対象の論理名の列(各要素は改行文字を含まない1行)
     * @param style        出力する物理名のケーススタイル
     * @param delimiter    論理名と物理名の区切り文字
     * @return 変換結果の行の列(入力と同じ順序・同じ要素数)
     */
    public Stream<String> convertLines(Stream<String> logicalNames, CaseStyle style, String delimiter) {
        return logicalNames.map(logicalName -> convertLine(logicalName, style, delimiter));
    }

    /**
     * 辞書を再読み込みする。呼び出し元が明示的に呼び出すことでのみ実行され、ファイル変更の自動検知は
     * 行わない。リロードはアトミックに行われ、実行中の他スレッドからの{@link #convert}呼び出しは、
     * 差し替え前・差し替え後いずれかの完全な辞書を一貫して参照する。
     */
    public void reload() {
        dictionaryHolder.reload();
    }
}
