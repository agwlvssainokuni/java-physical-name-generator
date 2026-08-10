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

/**
 * 辞書の1エントリ。
 *
 * @param sourceTerm 見出し語(日本語または英数字)
 * @param targetTerm 対応する英語表記。単一の英単語、またはスペース区切りの複数語フレーズ
 * @param priority   複数候補時の優先順位。値が小さいほど優先度が高い
 */
public record DictionaryEntry(String sourceTerm, String targetTerm, int priority) {
}
