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
 * {@code pnamegen.web}配下の設定プロパティ。
 *
 * @param dictionaryFiles 起動時に読み込む辞書ファイルのパス一覧(未設定の場合は空リスト)
 */
@ConfigurationProperties(prefix = "pnamegen.web")
public record WebProperties(List<String> dictionaryFiles) {

    public WebProperties {
        dictionaryFiles = dictionaryFiles == null ? List.of() : dictionaryFiles;
    }
}
