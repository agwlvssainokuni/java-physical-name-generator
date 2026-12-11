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

package cherry.pnamegen.core.lookup;

import cherry.pnamegen.core.dictionary.DictionarySource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * {@link Dictionary}の現在有効なスナップショットを保持し、リロード(再構築+アトミックな参照差し替え)を提供する。
 * リロードは呼び出し元が明示的に{@link #reload()}を呼び出すことでのみ実行される(自動検知は行わない)。
 */
public class DictionaryHolder {

    private static final Logger log = LoggerFactory.getLogger(DictionaryHolder.class);

    private final List<DictionarySource> sources;
    private final AtomicReference<Dictionary> current;

    public DictionaryHolder(List<DictionarySource> sources) {
        this.sources = List.copyOf(sources);
        this.current = new AtomicReference<>(new Dictionary(this.sources));
    }

    /**
     * 現在有効な{@link Dictionary}のスナップショットを返す。
     */
    public Dictionary current() {
        return current.get();
    }

    /**
     * 辞書を再読み込みする。新しい{@link Dictionary}を構築してから、現在の参照をアトミックに差し替える。
     */
    public void reload() {
        current.set(new Dictionary(sources));
        log.info("辞書をリロードしました");
    }
}
