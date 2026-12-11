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

package cherry.pnamegen.web;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * {@code pnamegen}配下の設定プロパティ。
 * <p>
 * 辞書ファイルは、cliと共通の名前で指定する。設定ファイル・システムプロパティでは{@code pnamegen.dictionary}、
 * 環境変数では{@code PNAMEGEN_DICTIONARY}(カンマ区切り)、コマンドライン引数では{@code --dictionary}
 * ({@link CommandLineAliases}で{@code --pnamegen.dictionary}に読み替える)で指定する。
 *
 * @param dictionary 起動時に読み込む辞書ファイルのパス一覧(先に指定したものほど優先)。各パスの前後の空白は除き、
 *                   空の要素は無視する(cliと同じ扱い)。未設定の場合は空リスト
 */
@ConfigurationProperties(prefix = "pnamegen")
public record PnamegenProperties(List<String> dictionary) {

    public PnamegenProperties {
        dictionary = dictionary == null ? List.of() : dictionary.stream()
                .map(String::strip)
                .filter(path -> !path.isEmpty())
                .toList();
    }
}
