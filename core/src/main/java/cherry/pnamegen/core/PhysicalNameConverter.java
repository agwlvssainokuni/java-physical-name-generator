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

import cherry.pnamegen.core.dictionary.DictionaryHolder;
import cherry.pnamegen.core.dictionary.DictionarySource;
import cherry.pnamegen.core.format.CaseFormatter;
import cherry.pnamegen.core.segment.Segment;
import cherry.pnamegen.core.segment.WordSegmenter;
import cherry.pnamegen.core.translate.RomajiConverter;
import cherry.pnamegen.core.translate.TranslationResolver;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * 日本語論理名から物理名を生成する、coreモジュールの唯一の公開API。
 * スレッドセーフであり、シングルトンとして初期化し再利用されることを想定している
 * (Kuromojiトークナイザの初期化コストが大きいため)。
 */
public class PhysicalNameConverter {

    private final DictionaryHolder dictionaryHolder;
    private final WordSegmenter wordSegmenter;
    private final TranslationResolver translationResolver;
    private final CaseFormatter caseFormatter;

    public PhysicalNameConverter(List<DictionarySource> dictionarySources) {
        this.dictionaryHolder = new DictionaryHolder(dictionarySources);
        this.wordSegmenter = new WordSegmenter(dictionaryHolder);
        this.translationResolver = new TranslationResolver(new RomajiConverter());
        this.caseFormatter = new CaseFormatter();
    }

    /**
     * 日本語論理名を、指定されたケーススタイルの物理名に変換する。
     *
     * @param input 変換対象の論理名。{@code null}の場合は{@code null}を、空文字列の場合は空文字列を返す
     * @param style 出力する物理名のケーススタイル({@code null}は許容しない)
     * @return 変換後の物理名
     */
    public @Nullable String convert(@Nullable String input, CaseStyle style) {
        if (input == null) {
            return null;
        }
        if (input.isEmpty()) {
            return "";
        }
        List<Segment> segments = wordSegmenter.segment(input);
        List<String> words = translationResolver.resolve(segments);
        return caseFormatter.format(words, style);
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
