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

import java.nio.file.Path;
import java.util.Locale;

/**
 * ファイルパスの拡張子から適切な{@link DictionarySource}実装を生成するファクトリ。
 */
public class DictionarySources {

    private DictionarySources() {
    }

    /**
     * ファイルパスの拡張子(`.properties`/`.csv`/`.tsv`)から{@link DictionarySource}を生成する。
     *
     * @throws PhysicalNameConversionException 拡張子がサポート対象外の場合
     */
    public static DictionarySource fromPath(Path path) {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".properties")) {
            return new PropertiesDictionarySource(path);
        }
        if (name.endsWith(".csv")) {
            return new CsvDictionarySource(path);
        }
        if (name.endsWith(".tsv")) {
            return new TsvDictionarySource(path);
        }
        throw new PhysicalNameConversionException(
                "サポートされない辞書ファイル形式です(.properties/.csv/.tsvのみ対応): " + path);
    }
}
