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

package cherry.pnamegen.cli;

import cherry.pnamegen.core.CaseStyle;
import cherry.pnamegen.core.PhysicalNameConversionException;
import cherry.pnamegen.core.PhysicalNameConverter;
import cherry.pnamegen.core.dictionary.DictionaryFormat;
import cherry.pnamegen.core.dictionary.DictionarySource;
import cherry.pnamegen.core.dictionary.FileDictionarySource;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;

/**
 * cliの唯一のエントリポイント。オプション/位置引数の定義、{@link CliArguments}の組み立て(検証を含む)、
 * {@link PhysicalNameConverter}の生成、{@link LineConverter}への委譲、および例外発生時のエラーハンドリングを担う。
 */
@Command(name = "pnamegen", mixinStandardHelpOptions = true,
        description = "日本語論理名を物理名(DB物理名/プログラム識別子)に変換します。")
public class ConvertCommand implements Callable<Integer> {

    private static final Logger log = LoggerFactory.getLogger(ConvertCommand.class);

    /** {@code --case}省略時の既定値を指定するシステムプロパティ名。 */
    static final String DEFAULT_CASE_PROPERTY = "pnamegen.cli.default-case-style";

    /** {@code --case}省略時の既定値を指定する環境変数名。 */
    static final String DEFAULT_CASE_ENV = "PNAMEGEN_CLI_DEFAULT_CASE_STYLE";

    @Parameters(description = "入力ファイル(省略時は標準入力から読み込む)")
    private List<Path> inputFiles = new ArrayList<>();

    @Option(names = "--dictionary", description = "辞書ファイル(.properties/.csv/.tsv)。複数回指定可")
    private List<Path> dictionaryFiles = new ArrayList<>();

    @Option(names = "--output", description = "出力先ファイル(省略時は標準出力)")
    private @Nullable Path outputFile;

    /**
     * 省略時の既定値は、システムプロパティ{@value #DEFAULT_CASE_PROPERTY}、環境変数{@value #DEFAULT_CASE_ENV}、
     * {@code camelCase}の順に解決する。
     */
    @Option(names = "--case", completionCandidates = CaseTokens.class,
            defaultValue = "${sys:" + DEFAULT_CASE_PROPERTY + ":-${env:" + DEFAULT_CASE_ENV + ":-camelCase}}",
            description = "出力ケーススタイル: ${COMPLETION-CANDIDATES}(既定値: ${DEFAULT-VALUE})")
    private String caseToken = CaseStyle.LOWER_CAMEL_CASE.token();

    @Option(names = "--delimiter", description = "入出力の区切り文字(省略時はタブ文字)")
    private String delimiter = "\t";

    private final LineConverter lineConverter = new LineConverter();

    @Override
    public Integer call() {
        try {
            CliArguments arguments = buildArguments();
            List<DictionarySource> sources = arguments.dictionaryFiles().stream()
                    .<DictionarySource>map(FileDictionarySource::of)
                    .toList();
            PhysicalNameConverter converter = new PhysicalNameConverter(sources);
            lineConverter.convert(arguments, converter);
            return 0;
        } catch (IllegalArgumentException e) {
            return reportError("引数エラー", e);
        } catch (IOException e) {
            return reportError("入出力エラー", e);
        } catch (PhysicalNameConversionException e) {
            return reportError("変換エラー", e);
        }
    }

    private Integer reportError(String category, Exception e) {
        System.err.println("エラー: " + e.getMessage());
        log.error(category, e);
        return 1;
    }

    /**
     * コマンドライン引数を検証し、{@link CliArguments}を組み立てる。
     *
     * @throws IllegalArgumentException 引数が不正な場合
     */
    private CliArguments buildArguments() {
        for (Path path : dictionaryFiles) {
            if (!Files.exists(path)) {
                throw new IllegalArgumentException("辞書ファイルが見つかりません: " + path);
            }
            if (DictionaryFormat.fromPath(path).isEmpty()) {
                throw new IllegalArgumentException(
                        "サポートされない辞書ファイル形式です(.properties/.csv/.tsvのみ対応): " + path);
            }
        }
        for (Path path : inputFiles) {
            if (!Files.exists(path)) {
                throw new IllegalArgumentException("入力ファイルが見つかりません: " + path);
            }
        }

        CaseStyle style = CaseStyle.fromToken(caseToken)
                .orElseThrow(() -> new IllegalArgumentException(
                        "不正な--case値です(" + String.join("/", new CaseTokens()) + "のいずれかを指定してください): "
                                + caseToken));

        return new CliArguments(inputFiles, dictionaryFiles, Optional.ofNullable(outputFile), style, delimiter);
    }

    /**
     * {@code --case}に指定可能なトークンの一覧(ヘルプ表示・エラーメッセージ用)。
     */
    static class CaseTokens implements Iterable<String> {
        @Override
        public Iterator<String> iterator() {
            return Arrays.stream(CaseStyle.values()).map(CaseStyle::token).iterator();
        }
    }
}
