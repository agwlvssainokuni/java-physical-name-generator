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

import cherry.pnamegen.core.CaseStyle;
import cherry.pnamegen.core.ConversionResult;
import cherry.pnamegen.core.PhysicalNameConverter;
import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpSchema.ToolAnnotations;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 論理名を一括で物理名に変換し、辞書に登録されていない語とあわせて返すツール。
 */
class ConvertNamesTool implements PnamegenTool {

    static final String NAME = "convert_names";

    private static final CaseStyle DEFAULT_CASE_STYLE = CaseStyle.LOWER_CAMEL_CASE;

    private final DictionaryStore dictionaries;

    ConvertNamesTool(DictionaryStore dictionaries) {
        this.dictionaries = dictionaries;
    }

    @Override
    public McpSchema.Tool definition() {
        McpJsonMapper json = McpJsonDefaults.getMapper();
        String caseStyles = Arrays.stream(CaseStyle.values())
                .map(style -> "\"" + style.token() + "\"")
                .collect(Collectors.joining(", "));
        return McpSchema.Tool.builder(NAME, json, """
                        {
                          "type": "object",
                          "properties": {
                            "names": {
                              "type": "array",
                              "items": {"type": "string", "maxLength": 1000},
                              "minItems": 1,
                              "maxItems": 200,
                              "description": "変換する論理名(例: [\\"顧客名\\", \\"注文日時\\"])"
                            },
                            "caseStyle": {
                              "type": "string",
                              "enum": [%s],
                              "default": "%s",
                              "description": "物理名の形式。大文字・小文字の違いも区別する(例: SNAKE_CASEはCUSTOMER_NAME、CamelCaseはCustomerName)"
                            },
                            "includeParts": {
                              "type": "boolean",
                              "default": false,
                              "description": "trueの場合、論理名をどう区切り、各部分をどの単語にしたかの内訳(parts)を含める。変換結果が意図と異なる原因を調べるときに使う"
                            }
                          },
                          "required": ["names"],
                          "additionalProperties": false
                        }
                        """.formatted(caseStyles, DEFAULT_CASE_STYLE.token()))
                .title("論理名を物理名に変換")
                .description("""
                        日本語の論理名を、辞書に基づいて物理名(DBのテーブル名・カラム名、プログラムの識別子)に変換する。\
                        辞書にない日本語はローマ字にし、その語をunregisteredTermsに示す。\
                        語の区切りは推定のため、unregisteredTermsの語がそのまま辞書の見出し語に適するとは限らない\
                        (例: 「時間帯」が「時間」+「帯」に分かれた場合、登録するのは「時間帯」)。\
                        物理名が数字で始まる場合や予約語と一致する場合も、そのまま返す。""")
                .outputSchema(json, """
                        {
                          "type": "object",
                          "properties": {
                            "caseStyle": {"type": "string"},
                            "results": {
                              "type": "array",
                              "description": "変換結果(namesと同じ順序・同じ件数)",
                              "items": {
                                "type": "object",
                                "properties": {
                                  "input": {"type": "string", "description": "論理名"},
                                  "output": {"type": "string", "description": "物理名。論理名が記号のみの場合等は空文字列"},
                                  "unregisteredTerms": {
                                    "type": "array",
                                    "items": {"type": "string"},
                                    "description": "この論理名に含まれる、辞書にない日本語の語"
                                  },
                                  "parts": {
                                    "type": "array",
                                    "items": {
                                      "type": "object",
                                      "properties": {
                                        "text": {"type": "string"},
                                        "words": {"type": "array", "items": {"type": "string"}},
                                        "origin": {
                                          "type": "string",
                                          "enum": [%s],
                                          "description": "DICTIONARY: 辞書の訳語、ROMAJI: 辞書にない日本語(読みを推定できない場合wordsは空)、ALPHANUMERIC: 辞書にない英数字"
                                        }
                                      },
                                      "required": ["text", "words", "origin"]
                                    }
                                  }
                                },
                                "required": ["input", "output", "unregisteredTerms"]
                              }
                            },
                            "unregisteredTerms": {
                              "type": "array",
                              "items": {"type": "string"},
                              "description": "全体での、辞書にない日本語の語(出現順、重複なし)"
                            }
                          },
                          "required": ["caseStyle", "results", "unregisteredTerms"]
                        }
                        """.formatted(Arrays.stream(ConversionResult.Origin.values())
                        .map(origin -> "\"" + origin + "\"")
                        .collect(Collectors.joining(", "))))
                .annotations(ToolAnnotations.builder().readOnlyHint(true).openWorldHint(false).build())
                .build();
    }

    @Override
    public Map<String, Object> call(ToolArguments arguments) {
        CaseStyle style = CaseStyle.fromToken(arguments.string("caseStyle", DEFAULT_CASE_STYLE.token())).orElseThrow();
        boolean includeParts = arguments.bool("includeParts", false);

        PhysicalNameConverter converter = dictionaries.current().converter();
        List<ConversionResult> results = arguments.strings("names").stream()
                .map(name -> converter.convertWithDetails(name, style))
                .toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("caseStyle", style.token());
        response.put("results", results.stream().map(result -> toJson(result, includeParts)).toList());
        response.put("unregisteredTerms",
                results.stream().flatMap(result -> result.unregisteredTerms().stream()).distinct().toList());
        return response;
    }

    private static Map<String, Object> toJson(ConversionResult result, boolean includeParts) {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("input", result.input());
        json.put("output", result.output());
        json.put("unregisteredTerms", result.unregisteredTerms());
        if (includeParts) {
            json.put("parts", result.parts().stream().map(ConvertNamesTool::toJson).toList());
        }
        return json;
    }

    private static Map<String, Object> toJson(ConversionResult.Part part) {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("text", part.text());
        json.put("words", part.words());
        json.put("origin", part.origin().name());
        return json;
    }
}
