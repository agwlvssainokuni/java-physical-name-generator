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

package cherry.pnamegen.mcp;

import cherry.pnamegen.core.PhysicalNameConversionException;
import cherry.pnamegen.core.PhysicalNameConverter;
import cherry.pnamegen.core.dictionary.DictionaryEntry;
import cherry.pnamegen.core.dictionary.DictionarySource;
import cherry.pnamegen.core.dictionary.FileDictionarySource;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 辞書ファイル群と、それを用いる変換器を保持する。変換と辞書の検索が常に同じ内容の辞書を参照するよう、両者を1つの
 * {@link Snapshot}にまとめ、再読み込みではまとめて差し替える。スレッドセーフである。
 */
public class DictionaryStore {

    private final List<Path> paths;
    private final AtomicReference<Snapshot> current;

    /**
     * @param paths 辞書ファイルのパス(先のものほど優先する)
     * @throws PhysicalNameConversionException 辞書ファイルの形式がサポート対象外の場合、または読み込みに失敗した場合
     */
    public DictionaryStore(List<Path> paths) {
        this.paths = List.copyOf(paths);
        this.current = new AtomicReference<>(load(this.paths));
    }

    /**
     * 辞書ファイルのパス(指定された表記のまま、優先順)。
     */
    public List<Path> paths() {
        return paths;
    }

    /**
     * 現在有効な辞書の内容。
     */
    public Snapshot current() {
        return current.get();
    }

    /**
     * すべての辞書ファイルを読み直す。失敗した場合は、それまでの内容を保持する。
     *
     * @return 読み直した内容
     * @throws PhysicalNameConversionException 読み込みに失敗した場合
     */
    public Snapshot reload() {
        Snapshot loaded = load(paths);
        current.set(loaded);
        return loaded;
    }

    private static Snapshot load(List<Path> paths) {
        List<DictionaryFile> files = paths.stream()
                .map(path -> new DictionaryFile(path, FileDictionarySource.of(path).load()))
                .toList();
        List<DictionarySource> sources = files.stream()
                .<DictionarySource>map(file -> file::entries)
                .toList();
        return new Snapshot(files, new PhysicalNameConverter(sources));
    }

    /**
     * ある時点での辞書の内容。
     *
     * @param files     辞書ファイル(優先順)
     * @param converter {@code files}の内容を辞書とする変換器
     */
    public record Snapshot(List<DictionaryFile> files, PhysicalNameConverter converter) {
    }

    /**
     * 読み込んだ辞書ファイル1つ。
     *
     * @param path    指定されたパス
     * @param entries 辞書エントリ(記載順)
     */
    public record DictionaryFile(Path path, List<DictionaryEntry> entries) {
    }
}
