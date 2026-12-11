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

import cherry.pnamegen.core.PhysicalNameConversionException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * 辞書ファイルから辞書エントリ群を読み込む{@link DictionarySource}実装。文字コードはUTF-8を前提とする。
 * ファイルは{@link #load()}の呼び出しごとに読み直すため、リロード時にはファイルの最新の内容が反映される。
 */
public class FileDictionarySource implements DictionarySource {

    private final Path path;
    private final DictionaryFormat format;

    public FileDictionarySource(Path path, DictionaryFormat format) {
        this.path = path;
        this.format = format;
    }

    /**
     * ファイルパスの拡張子({@code .properties}/{@code .csv}/{@code .tsv})から形式を判定して生成する。
     *
     * @throws PhysicalNameConversionException 拡張子がサポート対象外の場合
     */
    public static FileDictionarySource of(Path path) {
        DictionaryFormat format = DictionaryFormat.fromPath(path)
                .orElseThrow(() -> new PhysicalNameConversionException(
                        "サポートされない辞書ファイル形式です(.properties/.csv/.tsvのみ対応): " + path));
        return new FileDictionarySource(path, format);
    }

    /**
     * 辞書ファイルの形式。
     */
    public DictionaryFormat format() {
        return format;
    }

    /**
     * @throws PhysicalNameConversionException ファイルの読み込みに失敗した場合
     */
    @Override
    public List<DictionaryEntry> load() {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8))) {
            return format.parse(reader);
        } catch (IOException e) {
            throw new PhysicalNameConversionException(
                    "辞書ファイル(" + format.displayName() + ")の読み込みに失敗しました: " + path, e);
        }
    }
}
