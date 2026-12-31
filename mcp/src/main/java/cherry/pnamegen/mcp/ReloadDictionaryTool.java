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
import cherry.pnamegen.mcp.DictionaryStore.DictionaryFile;
import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpSchema.ToolAnnotations;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * 辞書ファイルを読み直すツール。
 */
class ReloadDictionaryTool implements PnamegenTool {

    static final String NAME = "reload_dictionary";

    private final DictionaryStore dictionaries;

    ReloadDictionaryTool(DictionaryStore dictionaries) {
        this.dictionaries = dictionaries;
    }

    @Override
    public McpSchema.Tool definition() {
        McpJsonMapper json = McpJsonDefaults.getMapper();
        return McpSchema.Tool.builder(NAME, json, """
                        {"type": "object", "properties": {}, "additionalProperties": false}
                        """)
                .title("辞書を再読み込み")
                .description("""
                        辞書ファイルを読み直し、編集した内容をconvert_namesとlookup_termsに反映する。\
                        ファイルの変更は自動では反映されないため、編集した後に呼び出す。\
                        読み込みに失敗した場合は、以前の内容を使い続ける。\
                        形式の誤った行(区切り文字がない等)は読み飛ばすため、追加した分だけentryCountが増えたことを確認する。""")
                .outputSchema(json, """
                        {
                          "type": "object",
                          "properties": {
                            "dictionaries": {
                              "type": "array",
                              "description": "読み込んだ辞書ファイル(先のものほど優先)",
                              "items": {
                                "type": "object",
                                "properties": {
                                  "path": {"type": "string"},
                                  "entryCount": {"type": "integer", "description": "読み込んだエントリの件数"},
                                  "previousEntryCount": {"type": "integer", "description": "読み直す前のエントリの件数"}
                                },
                                "required": ["path", "entryCount", "previousEntryCount"]
                              }
                            }
                          },
                          "required": ["dictionaries"]
                        }
                        """)
                // 他のツールの結果を変えるため、readOnlyとはしない(並行して実行してよいと解釈させない)
                .annotations(ToolAnnotations.builder().readOnlyHint(false).destructiveHint(false).idempotentHint(true)
                        .openWorldHint(false).build())
                .build();
    }

    @Override
    public Map<String, Object> call(ToolArguments arguments) {
        List<DictionaryFile> before = dictionaries.current().files();
        List<DictionaryFile> after;
        try {
            after = dictionaries.reload().files();
        } catch (PhysicalNameConversionException e) {
            throw new PhysicalNameConversionException(
                    "辞書の再読み込みに失敗しました。以前の辞書を引き続き使用します: " + ErrorMessages.describe(e));
        }
        // 辞書ファイルの指定は起動後に変わらないため、再読み込みの前後で要素は1対1に対応する
        return Map.of("dictionaries",
                IntStream.range(0, after.size()).mapToObj(i -> toJson(before.get(i), after.get(i))).toList());
    }

    private static Map<String, Object> toJson(DictionaryFile before, DictionaryFile after) {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("path", after.path().toString());
        json.put("entryCount", after.entries().size());
        json.put("previousEntryCount", before.entries().size());
        return json;
    }
}
