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
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Callable;

/**
 * cliの唯一のエントリポイント。オプション/位置引数の定義、{@link CliArguments}の組み立て(検証を含む)、
 * {@link PhysicalNameConverter}の生成、{@link LineConverter}への委譲、および例外発生時のエラーハンドリングを担う。
 */
@Command(name = "pnamegen", mixinStandardHelpOptions = true, versionProvider = VersionProvider.class,
        description = "日本語論理名を物理名(DB物理名/プログラム識別子)に変換します。")
public class ConvertCommand implements Callable<Integer> {

    private static final Logger log = LoggerFactory.getLogger(ConvertCommand.class);

    /** {@code --case}省略時の既定値を指定するシステムプロパティ名。 */
    static final String DEFAULT_CASE_PROPERTY = "pnamegen.cli.default-case-style";

    /** {@code --case}省略時の既定値を指定する環境変数名。 */
    static final String DEFAULT_CASE_ENV = "PNAMEGEN_CLI_DEFAULT_CASE_STYLE";

    /** {@code --dictionary}省略時の既定値を指定するシステムプロパティ名(webの設定プロパティ名と共通)。 */
    static final String DEFAULT_DICTIONARY_PROPERTY = "pnamegen.dictionary";

    /** {@code --dictionary}省略時の既定値を指定する環境変数名(webと共通)。 */
    static final String DEFAULT_DICTIONARY_ENV = "PNAMEGEN_DICTIONARY";

    @Parameters(description = "入力ファイル(省略時は標準入力から読み込む)")
    private List<Path> inputFiles = new ArrayList<>();

    /**
     * 複数回の指定とカンマ区切りの指定のどちらも受け付ける(先に指定したものほど優先)。省略時の既定値は、
     * システムプロパティ{@value #DEFAULT_DICTIONARY_PROPERTY}、環境変数{@value #DEFAULT_DICTIONARY_ENV}の順に解決する
     * (いずれも未設定の場合は辞書なし)。webの設定プロパティと同様に、各パスの前後の空白は除き、空の要素は無視する。
     */
    @Option(names = "--dictionary", split = ",", paramLabel = "<dictionaryFile>",
            defaultValue = "${sys:" + DEFAULT_DICTIONARY_PROPERTY + ":-${env:" + DEFAULT_DICTIONARY_ENV + "}}",
            description = "辞書ファイル(.properties/.csv/.tsv)。複数回指定またはカンマ区切りで複数指定可(先に指定したものほど優先)")
    private List<String> dictionaryFiles = new ArrayList<>();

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

    @Option(names = "--show-unregistered",
            description = "辞書に登録されていない語(ローマ字で変換した日本語)を3列目に出力する(複数ある場合は空白区切り)")
    private boolean showUnregistered;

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

    /**
     * 想定内のエラー(引数・入出力・変換)を報告する。利用者向けには原因を含むメッセージを1行で標準エラー出力に出し、
     * スタックトレースはdebugレベルのログにのみ出力する
     * ({@code -Dorg.slf4j.simpleLogger.defaultLogLevel=debug}で表示できる)。
     * 想定外の例外はここでは扱わず、picocliの既定の処理(スタックトレースの表示)に委ねる。
     */
    private Integer reportError(String category, Exception e) {
        System.err.println("エラー: " + describe(e));
        log.debug(category, e);
        return 1;
    }

    /** 原因の連鎖をたどる上限(循環参照への備え)。 */
    private static final int MAX_CAUSE_DEPTH = 10;

    /**
     * 例外を、原因の連鎖を含めて1行のメッセージにする(例: {@code 辞書ファイルの読み込みに失敗しました: a.csv
     * (原因: AccessDeniedException: a.csv)})。
     */
    static String describe(Throwable e) {
        StringBuilder sb = new StringBuilder(messageOf(e));
        Throwable cause = e.getCause();
        for (int depth = 0; cause != null && depth < MAX_CAUSE_DEPTH; depth++, cause = cause.getCause()) {
            sb.append(" (原因: ").append(messageOf(cause)).append(')');
        }
        return sb.toString();
    }

    /**
     * 例外のメッセージ。本アプリケーションが利用者向けのメッセージを設定する例外はそのメッセージを、
     * それ以外(JDKの入出力例外等、メッセージがファイルパスのみの場合がある)は例外の種類を添えたメッセージを返す。
     */
    private static String messageOf(Throwable e) {
        String message = Objects.toString(e.getMessage(), "");
        boolean userFacing = e instanceof IllegalArgumentException || e instanceof PhysicalNameConversionException
                || e instanceof InvalidInputException;
        if (userFacing && !message.isEmpty()) {
            return message;
        }
        String type = e.getClass().getSimpleName();
        return message.isEmpty() ? type : type + ": " + message;
    }

    /**
     * コマンドライン引数を検証し、{@link CliArguments}を組み立てる。
     *
     * @throws IllegalArgumentException 引数が不正な場合
     */
    private CliArguments buildArguments() {
        List<Path> dictionaryPaths = dictionaryFiles.stream()
                .map(String::strip)
                .filter(path -> !path.isEmpty())
                .map(Path::of)
                .toList();
        for (Path path : dictionaryPaths) {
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

        return new CliArguments(inputFiles, dictionaryPaths, Optional.ofNullable(outputFile), style, delimiter,
                showUnregistered);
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
