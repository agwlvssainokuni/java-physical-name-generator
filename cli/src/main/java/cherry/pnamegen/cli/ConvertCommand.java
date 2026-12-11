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
import cherry.pnamegen.core.dictionary.DictionarySource;
import cherry.pnamegen.core.dictionary.FileDictionarySource;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

/**
 * cliの唯一のエントリポイント。オプション/位置引数の定義、{@link CliArguments}の組み立て、
 * 辞書ソースの生成、{@link PhysicalNameConverter}の生成、{@link LineConverter}への委譲、
 * および例外発生時のエラーハンドリングを担う。
 */
@Component
@Command(name = "pnamegen", mixinStandardHelpOptions = true,
        description = "日本語論理名を物理名(DB物理名/プログラム識別子)に変換します。")
public class ConvertCommand implements Callable<Integer> {

    private static final Logger log = LoggerFactory.getLogger(ConvertCommand.class);

    @Parameters(description = "入力ファイル(省略時は標準入力から読み込む)")
    private List<Path> inputFiles = new ArrayList<>();

    @Option(names = "--dictionary", description = "辞書ファイル(.properties/.csv/.tsv)。複数回指定可")
    private List<Path> dictionaryFiles = new ArrayList<>();

    @Option(names = "--output", description = "出力先ファイル(省略時は標準出力)")
    private @Nullable Path outputFile;

    @Option(names = "--case",
            description = "出力ケーススタイル: camelCase, CamelCase, snake_case, SNAKE_CASE, kebab-case, KEBAB-CASE"
                    + "(省略時は既定値を使用)")
    private @Nullable String caseToken;

    @Option(names = "--delimiter", description = "入出力の区切り文字(省略時はタブ文字)")
    private String delimiter = "\t";

    @Value("${pnamegen.cli.default-case-style:camelCase}")
    private String defaultCaseToken = "camelCase";

    private final LineConverter lineConverter = new LineConverter();

    @Override
    public Integer call() {
        try {
            CliArguments arguments = buildArguments();
            List<DictionarySource> sources = new ArrayList<>();
            for (Path path : arguments.dictionaryFiles()) {
                sources.add(createSource(path));
            }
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

    private CliArguments buildArguments() {
        for (Path path : dictionaryFiles) {
            if (!Files.exists(path)) {
                throw new IllegalArgumentException("辞書ファイルが見つかりません: " + path);
            }
        }
        for (Path path : inputFiles) {
            if (!Files.exists(path)) {
                throw new IllegalArgumentException("入力ファイルが見つかりません: " + path);
            }
        }

        String token = (caseToken != null) ? caseToken : defaultCaseToken;
        CaseStyle style = CaseStyle.fromToken(token)
                .orElseThrow(() -> new IllegalArgumentException(
                        "不正な--case値です(" + validCaseTokens() + "のいずれかを指定してください): " + token));

        return new CliArguments(inputFiles, dictionaryFiles, Optional.ofNullable(outputFile), style, delimiter);
    }

    private static String validCaseTokens() {
        return Arrays.stream(CaseStyle.values()).map(CaseStyle::token).collect(Collectors.joining("/"));
    }

    private DictionarySource createSource(Path path) {
        try {
            return FileDictionarySource.of(path);
        } catch (PhysicalNameConversionException e) {
            throw new IllegalArgumentException(e.getMessage(), e);
        }
    }
}
