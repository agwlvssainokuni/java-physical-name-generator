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
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * CSV形式(1行1エントリ、{@code sourceTerm,targetTerm})の{@link DictionarySource}実装。
 * 行の記載順を辞書エントリの優先順位として保持する。文字コードはUTF-8を前提とする。
 * 引用符やエスケープを含む複雑なCSVは対象としない、単純な形式のみをサポートする。
 */
public class CsvDictionarySource implements DictionarySource {

    private final Supplier<InputStream> inputSupplier;

    public CsvDictionarySource(Path path) {
        this(() -> {
            try {
                return Files.newInputStream(path);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    public CsvDictionarySource(Supplier<InputStream> inputSupplier) {
        this.inputSupplier = inputSupplier;
    }

    @Override
    public List<DictionaryEntry> load() {
        List<DictionaryEntry> entries = new ArrayList<>();
        try (InputStream in = inputSupplier.get();
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            int priority = 0;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.strip();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                int commaIndex = trimmed.indexOf(',');
                if (commaIndex < 0) {
                    continue;
                }
                String sourceTerm = trimmed.substring(0, commaIndex).strip();
                String targetTerm = trimmed.substring(commaIndex + 1).strip();
                if (sourceTerm.isEmpty() || targetTerm.isEmpty()) {
                    continue;
                }
                entries.add(new DictionaryEntry(sourceTerm, targetTerm, priority++));
            }
        } catch (IOException e) {
            throw new PhysicalNameConversionException("辞書ファイル(CSV形式)の読み込みに失敗しました", e);
        }
        return entries;
    }
}
