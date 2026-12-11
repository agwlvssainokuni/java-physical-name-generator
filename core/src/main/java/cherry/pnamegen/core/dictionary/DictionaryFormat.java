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

package cherry.pnamegen.core.dictionary;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * 辞書ファイルの形式。いずれも1行1エントリ({@code 見出し語<区切り文字>英語表記})の単純な行形式であり、
 * 形式ごとに異なるのは拡張子・コメント記号・区切り文字のみである。
 * 引用符やエスケープを含む複雑な記法(CSVのクォート、プロパティファイルの行継続等)は対象としない。
 * <p>
 * 行内で最初に現れた区切り文字で見出し語と英語表記に分けるため、見出し語にその形式の区切り文字
 * (PROPERTIESの{@code =}・{@code :}、CSVの{@code ,}、TSVのタブ)を含めることはできない。
 * 含める必要がある場合は、その文字を区切り文字としない形式を選ぶ(例: {@code ,}を含む見出し語はTSV形式で記述する)。
 * 英語表記側には区切り文字を含めてよい(2つ目以降の区切り文字は英語表記の一部となる)。
 */
public enum DictionaryFormat {

    /** プロパティファイル形式({@code sourceTerm=targetTerm}または{@code sourceTerm:targetTerm})。 */
    PROPERTIES(".properties", "プロパティ形式", "#!", "=:"),
    /** CSV形式({@code sourceTerm,targetTerm})。 */
    CSV(".csv", "CSV形式", "#", ","),
    /** TSV形式({@code sourceTerm<TAB>targetTerm})。 */
    TSV(".tsv", "TSV形式", "#", "\t");

    private final String extension;
    private final String displayName;
    private final String commentChars;
    private final String separatorChars;

    DictionaryFormat(String extension, String displayName, String commentChars, String separatorChars) {
        this.extension = extension;
        this.displayName = displayName;
        this.commentChars = commentChars;
        this.separatorChars = separatorChars;
    }

    /**
     * 形式の表示名(エラーメッセージ用)。
     */
    public String displayName() {
        return displayName;
    }

    /**
     * ファイルパスの拡張子(大文字小文字を区別しない)から形式を判定する。
     *
     * @return 判定できた場合はその形式、サポート対象外の拡張子の場合は空
     */
    public static Optional<DictionaryFormat> fromPath(Path path) {
        Path fileName = path.getFileName();
        if (fileName == null) {
            return Optional.empty();
        }
        String name = fileName.toString().toLowerCase(Locale.ROOT);
        for (DictionaryFormat format : values()) {
            if (name.endsWith(format.extension)) {
                return Optional.of(format);
            }
        }
        return Optional.empty();
    }

    /**
     * 辞書エントリ群を読み込む。空行・コメント行・区切り文字を含まない行・見出し語または英語表記が空の行は
     * 読み飛ばす。返すリストは記載順を保持する(先の行ほど優先度が高い)。
     */
    List<DictionaryEntry> parse(BufferedReader reader) throws IOException {
        List<DictionaryEntry> entries = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
            parseLine(line).ifPresent(entries::add);
        }
        return entries;
    }

    private Optional<DictionaryEntry> parseLine(String line) {
        String trimmed = line.strip();
        if (trimmed.isEmpty() || commentChars.indexOf(trimmed.charAt(0)) >= 0) {
            return Optional.empty();
        }
        int separatorIndex = indexOfSeparator(trimmed);
        if (separatorIndex < 0) {
            return Optional.empty();
        }
        String sourceTerm = trimmed.substring(0, separatorIndex).strip();
        String targetTerm = trimmed.substring(separatorIndex + 1).strip();
        if (sourceTerm.isEmpty() || targetTerm.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new DictionaryEntry(sourceTerm, targetTerm));
    }

    private int indexOfSeparator(String line) {
        for (int i = 0; i < line.length(); i++) {
            if (separatorChars.indexOf(line.charAt(i)) >= 0) {
                return i;
            }
        }
        return -1;
    }
}
