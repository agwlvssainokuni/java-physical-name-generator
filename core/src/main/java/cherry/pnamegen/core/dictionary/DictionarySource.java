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

import java.util.List;

/**
 * 辞書エントリ群を読み込むための抽象。
 */
public interface DictionarySource {

    /**
     * 辞書エントリ群を読み込んで返す。
     *
     * @return 読み込んだ辞書エントリのリスト。並び順が優先順位を表す(先のエントリほど優先度が高い)
     */
    List<DictionaryEntry> load();
}
