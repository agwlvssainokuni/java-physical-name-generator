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
import cherry.pnamegen.core.ConversionResult.Origin;
import cherry.pnamegen.core.PhysicalNameConverter;
import cherry.pnamegen.core.dictionary.DictionaryEntry;
import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpSchema.ToolAnnotations;

import java.nio.file.Path;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * 辞書を、日本語の見出し語・英語の訳語のどちらからでも検索するツール。
 */
class LookupTermsTool implements PnamegenTool {

    static final String NAME = "lookup_terms";

    private static final int DEFAULT_LIMIT = 20;

    /** 語の区切りとして同一視する文字の並び。既存の物理名(例: {@code postal_code})からも訳語を検索できるようにする。 */
    private static final Pattern SEPARATORS = Pattern.compile("[\\s_-]+");

    private final DictionaryStore dictionaries;

    LookupTermsTool(DictionaryStore dictionaries) {
        this.dictionaries = dictionaries;
    }

    @Override
    public McpSchema.Tool definition() {
        McpJsonMapper json = McpJsonDefaults.getMapper();
        return McpSchema.Tool.builder(NAME, json, """
                        {
                          "type": "object",
                          "properties": {
                            "terms": {
                              "type": "array",
                              "items": {"type": "string", "minLength": 1, "maxLength": 1000},
                              "minItems": 1,
                              "maxItems": 100,
                              "description": "検索する語。日本語(例: \\"解約\\")は見出し語、英語(例: \\"cancellation\\"、\\"postal_code\\")は訳語と照合する"
                            },
                            "limit": {
                              "type": "integer",
                              "minimum": 1,
                              "maximum": 100,
                              "default": %d,
                              "description": "1語あたりに返す件数の上限"
                            }
                          },
                          "required": ["terms"],
                          "additionalProperties": false
                        }
                        """.formatted(DEFAULT_LIMIT))
                .title("辞書を検索")
                .description("""
                        辞書に登録済みの見出し語(日本語)と訳語(英語)を検索する。\
                        新しい訳語を決める前に、関連する語の訳し方(例: 「解約予告」の訳から「解約」の訳)や、\
                        英単語がすでに別の日本語の訳語として使われていないかを調べるのに使う。\
                        検索する語を含むエントリも返す。大文字・小文字と全角・半角は区別しない。\
                        同じ見出し語が複数の辞書にある場合はすべて返し、変換に使われるものをusedInConversionで示す。""")
                .outputSchema(json, """
                        {
                          "type": "object",
                          "properties": {
                            "results": {
                              "type": "array",
                              "description": "検索結果(termsと同じ順序・同じ件数)",
                              "items": {
                                "type": "object",
                                "properties": {
                                  "term": {"type": "string", "description": "検索した語"},
                                  "totalMatches": {"type": "integer", "description": "一致した件数(matchesに含めなかったものを含む)"},
                                  "matches": {
                                    "type": "array",
                                    "description": "一致したエントリ。完全一致、短い(検索した語に近い)もの、優先する辞書のものの順",
                                    "items": {
                                      "type": "object",
                                      "properties": {
                                        "sourceTerm": {"type": "string", "description": "見出し語"},
                                        "targetTerm": {"type": "string", "description": "訳語(複数の単語は空白区切り)"},
                                        "dictionary": {"type": "string", "description": "辞書ファイルのパス"},
                                        "exact": {"type": "boolean", "description": "見出し語または訳語の全体が、検索した語と一致する"},
                                        "usedInConversion": {"type": "boolean", "description": "見出し語を変換すると、この訳語になる。falseの場合は、優先する別のエントリがある"}
                                      },
                                      "required": ["sourceTerm", "targetTerm", "dictionary", "exact", "usedInConversion"]
                                    }
                                  }
                                },
                                "required": ["term", "totalMatches", "matches"]
                              }
                            }
                          },
                          "required": ["results"]
                        }
                        """)
                .annotations(ToolAnnotations.builder().readOnlyHint(true).openWorldHint(false).build())
                .build();
    }

    @Override
    public Map<String, Object> call(ToolArguments arguments) {
        int limit = arguments.integer("limit", DEFAULT_LIMIT);
        DictionaryStore.Snapshot snapshot = dictionaries.current();
        List<Candidate> candidates = snapshot.files().stream()
                .flatMap(file -> file.entries().stream().map(entry -> Candidate.of(file.path(), entry)))
                .toList();
        List<Map<String, Object>> results = arguments.strings("terms").stream()
                .map(term -> lookup(term, limit, candidates, snapshot.converter()))
                .toList();
        return Map.of("results", results);
    }

    private static Map<String, Object> lookup(String term, int limit, List<Candidate> candidates,
                                              PhysicalNameConverter converter) {
        String query = normalize(term);
        // 並べ替えは安定であり、同順位のものは辞書の優先順・記載順を保つ
        List<Match> matches = query.isEmpty() ? List.of() : candidates.stream()
                .flatMap(candidate -> candidate.match(query))
                .sorted(Comparator.comparing(Match::exact).reversed().thenComparingInt(Match::matchedLength))
                .toList();
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("term", term);
        json.put("totalMatches", matches.size());
        json.put("matches", matches.stream().limit(limit).map(match -> toJson(match, converter)).toList());
        return json;
    }

    private static Map<String, Object> toJson(Match match, PhysicalNameConverter converter) {
        DictionaryEntry entry = match.candidate().entry();
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("sourceTerm", entry.sourceTerm());
        json.put("targetTerm", entry.targetTerm());
        json.put("dictionary", match.candidate().dictionary().toString());
        json.put("exact", match.exact());
        json.put("usedInConversion", isUsedInConversion(entry, converter));
        return json;
    }

    /**
     * 見出し語を実際に変換し、エントリの訳語になるかどうかを調べる(辞書の優先順位・照合の規則をここで再現しないため)。
     */
    private static boolean isUsedInConversion(DictionaryEntry entry, PhysicalNameConverter converter) {
        List<ConversionResult.Part> parts =
                converter.convertWithDetails(entry.sourceTerm(), CaseStyle.SNAKE_CASE).parts();
        List<String> words = Arrays.stream(entry.targetTerm().split(" ", -1)).filter(word -> !word.isEmpty()).toList();
        return parts.size() == 1 && parts.getFirst().origin() == Origin.DICTIONARY
                && parts.getFirst().words().equals(words);
    }

    /** 照合のために表記を揃える。全角・半角、大文字・小文字、語の区切り文字の違いを除く。 */
    private static String normalize(String text) {
        String folded = Normalizer.normalize(text, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
        return SEPARATORS.matcher(folded).replaceAll(" ").strip();
    }

    /**
     * 検索対象のエントリ。
     *
     * @param dictionary エントリを含む辞書ファイル
     * @param entry      エントリ
     * @param source     照合用の見出し語
     * @param target     照合用の訳語
     */
    private record Candidate(Path dictionary, DictionaryEntry entry, String source, String target) {

        static Candidate of(Path dictionary, DictionaryEntry entry) {
            return new Candidate(dictionary, entry, normalize(entry.sourceTerm()), normalize(entry.targetTerm()));
        }

        /** 見出し語または訳語が{@code query}を含む場合に、一致の内容を返す。 */
        Stream<Match> match(String query) {
            return Stream.of(source, target)
                    .filter(text -> text.contains(query))
                    .min(Comparator.comparingInt(String::length))
                    .map(text -> new Match(this, text.equals(query), text.length()))
                    .stream();
        }
    }

    /**
     * 検索に一致したエントリ。
     *
     * @param candidate     一致したエントリ
     * @param exact         全体が一致したかどうか
     * @param matchedLength 一致した見出し語または訳語の長さ
     */
    private record Match(Candidate candidate, boolean exact, int matchedLength) {
    }
}
