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

import cherry.pnamegen.core.PhysicalNameConversionException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * picocliの{@link CommandLine}経由で{@link ConvertCommand}を統合的に検証する。
 */
class ConvertCommandTest {

    private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    private PrintStream originalErr;

    @BeforeEach
    void requireDefaultCaseStyleNotConfiguredByEnvironment() {
        // 一部のテストは既定のケーススタイル(camelCase)を前提とする。環境変数はこのJVMの中では変更できないため、
        // 設定されている環境ではテストを実行しない(環境変数による既定値はCliProcessTestで子プロセスを使って検証する)
        assumeTrue(System.getenv(ConvertCommand.DEFAULT_CASE_ENV) == null,
                ConvertCommand.DEFAULT_CASE_ENV + "が設定されている環境では実行しない");
    }

    @BeforeEach
    void requireDefaultDictionaryNotConfiguredByEnvironment() {
        // 一部のテストは辞書なしを前提とする(環境変数による既定の辞書はCliProcessTestで子プロセスを使って検証する)
        assumeTrue(System.getenv(ConvertCommand.DEFAULT_DICTIONARY_ENV) == null,
                ConvertCommand.DEFAULT_DICTIONARY_ENV + "が設定されている環境では実行しない");
    }

    @BeforeEach
    void redirectStderr() {
        originalErr = System.err;
        System.setErr(new PrintStream(errContent, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreStderr() {
        System.setErr(originalErr);
    }

    private int execute(String... args) {
        return new CommandLine(new ConvertCommand()).execute(args);
    }

    @Test
    void convertsSuccessfullyToOutputFile(@TempDir Path tempDir) throws IOException {
        Path dictionary = tempDir.resolve("dict.properties");
        Files.writeString(dictionary, "顧客=customer\n", StandardCharsets.UTF_8);
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        int exitCode = execute("--dictionary", dictionary.toString(), "--case", "camelCase",
                "--output", output.toString(), input.toString());

        assertEquals(0, exitCode);
        assertEquals("顧客\tcustomer" + "\n", Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void showUnregisteredOptionAddsUnregisteredTermsColumn(@TempDir Path tempDir) throws IOException {
        Path dictionary = tempDir.resolve("dict.properties");
        Files.writeString(dictionary, "顧客=customer\n", StandardCharsets.UTF_8);
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客検索\n顧客\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        int exitCode = execute("--dictionary", dictionary.toString(), "--show-unregistered",
                "--output", output.toString(), input.toString());

        assertEquals(0, exitCode);
        assertEquals("顧客検索\tcustomerKensaku\t検索\n顧客\tcustomer\t\n",
                Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void acceptsCsvAndTsvDictionaries(@TempDir Path tempDir) throws IOException {
        Path csv = tempDir.resolve("dict.csv");
        Files.writeString(csv, "顧客,customer\n", StandardCharsets.UTF_8);
        Path tsv = tempDir.resolve("dict.tsv");
        Files.writeString(tsv, "名\tname\n", StandardCharsets.UTF_8);
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客名\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        int exitCode = execute("--dictionary", csv.toString(), "--dictionary", tsv.toString(),
                "--output", output.toString(), input.toString());

        assertEquals(0, exitCode);
        assertEquals("顧客名\tcustomerName" + "\n", Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void earlierDictionaryTakesPrecedenceForTheSameTerm(@TempDir Path tempDir) throws IOException {
        Path first = tempDir.resolve("first.properties");
        Files.writeString(first, "顧客=client\n", StandardCharsets.UTF_8);
        Path second = tempDir.resolve("second.properties");
        Files.writeString(second, "顧客=customer\n", StandardCharsets.UTF_8);
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        int exitCode = execute("--dictionary", first.toString(), "--dictionary", second.toString(),
                "--output", output.toString(), input.toString());

        assertEquals(0, exitCode);
        assertEquals("顧客\tclient" + "\n", Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void commaSeparatedDictionaryOptionKeepsPriorityOrder(@TempDir Path tempDir) throws IOException {
        Path first = tempDir.resolve("first.properties");
        Files.writeString(first, "顧客=client\n", StandardCharsets.UTF_8);
        Path second = tempDir.resolve("second.csv");
        Files.writeString(second, "顧客,customer\n名,name\n", StandardCharsets.UTF_8);
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客名\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        int exitCode = execute("--dictionary=" + first + "," + second, "--output", output.toString(), input.toString());

        assertEquals(0, exitCode);
        assertEquals("顧客名\tclientName" + "\n", Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void dictionaryPathsAreStrippedAndEmptyElementsIgnored(@TempDir Path tempDir) throws IOException {
        Path dictionary = tempDir.resolve("basic.properties");
        Files.writeString(dictionary, "顧客=customer\n名=name\n", StandardCharsets.UTF_8);
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客名\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        int exitCode = execute("--dictionary", " " + dictionary + " , ,", "--dictionary=",
                "--output", output.toString(), input.toString());

        assertEquals(0, exitCode, errContent.toString(StandardCharsets.UTF_8));
        assertEquals("顧客名\tcustomerName" + "\n", Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void defaultDictionaryCanBeGivenBySystemProperty(@TempDir Path tempDir) throws IOException {
        Path dictionary = tempDir.resolve("basic.properties");
        Files.writeString(dictionary, "顧客=customer\n名=name\n", StandardCharsets.UTF_8);
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客名\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        withSystemProperty(ConvertCommand.DEFAULT_DICTIONARY_PROPERTY, dictionary.toString(), () -> {
            int exitCode = execute("--output", output.toString(), input.toString());

            assertEquals(0, exitCode);
            assertEquals("顧客名\tcustomerName" + "\n", Files.readString(output, StandardCharsets.UTF_8));
        });
    }

    @Test
    void dictionaryOptionReplacesDefaultDictionaryFromSystemProperty(@TempDir Path tempDir) throws IOException {
        Path dictionary = tempDir.resolve("basic.properties");
        Files.writeString(dictionary, "顧客=client\n名=name\n", StandardCharsets.UTF_8);
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客名\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        // 既定値(存在しないファイル)は--dictionaryの指定で置き換えられ、読み込まれない
        withSystemProperty(ConvertCommand.DEFAULT_DICTIONARY_PROPERTY, tempDir.resolve("missing.properties").toString(),
                () -> {
                    int exitCode = execute("--dictionary", dictionary.toString(),
                            "--output", output.toString(), input.toString());

                    assertEquals(0, exitCode, errContent.toString(StandardCharsets.UTF_8));
                    assertEquals("顧客名\tclientName" + "\n", Files.readString(output, StandardCharsets.UTF_8));
                });
    }

    @Test
    void helpShowsDictionaryCanBeRepeatedOrCommaSeparated() {
        StringWriter out = new StringWriter();
        CommandLine commandLine = new CommandLine(new ConvertCommand());
        commandLine.setOut(new PrintWriter(out));

        assertEquals(0, commandLine.execute("--help"));
        String help = out.toString().replaceAll("\\s+", "");
        assertTrue(help.contains("--dictionary=<dictionaryFile>[,<dictionaryFile>...]"), help);
        assertTrue(help.contains("複数回指定またはカンマ区切りで複数指定可"), help);
    }

    private interface ThrowingRunnable {
        void run() throws IOException;
    }

    private static void withSystemProperty(String name, String value, ThrowingRunnable body) throws IOException {
        String original = System.getProperty(name);
        System.setProperty(name, value);
        try {
            body.run();
        } finally {
            if (original == null) {
                System.clearProperty(name);
            } else {
                System.setProperty(name, original);
            }
        }
    }

    @Test
    void concatenatesMultipleInputFilesWithCustomDelimiter(@TempDir Path tempDir) throws IOException {
        Path input1 = tempDir.resolve("in1.txt");
        Files.writeString(input1, "検索\n", StandardCharsets.UTF_8);
        Path input2 = tempDir.resolve("in2.txt");
        Files.writeString(input2, "機能\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        int exitCode = execute("--delimiter", ",", "--output", output.toString(),
                input1.toString(), input2.toString());

        assertEquals(0, exitCode);
        assertEquals("検索,kensaku" + "\n" + "機能,kinou" + "\n",
                Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void defaultCaseStyleIsCamelCase(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "検索機能\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        int exitCode = execute("--output", output.toString(), input.toString());

        assertEquals(0, exitCode);
        assertEquals("検索機能\tkensakuKinou" + "\n", Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void defaultCaseStyleCanBeChangedBySystemProperty(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "検索機能\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        String original = System.getProperty(ConvertCommand.DEFAULT_CASE_PROPERTY);
        System.setProperty(ConvertCommand.DEFAULT_CASE_PROPERTY, "SNAKE_CASE");
        try {
            int exitCode = execute("--output", output.toString(), input.toString());

            assertEquals(0, exitCode);
            assertEquals("検索機能\tKENSAKU_KINOU" + "\n",
                    Files.readString(output, StandardCharsets.UTF_8));
        } finally {
            if (original == null) {
                System.clearProperty(ConvertCommand.DEFAULT_CASE_PROPERTY);
            } else {
                System.setProperty(ConvertCommand.DEFAULT_CASE_PROPERTY, original);
            }
        }
    }

    @Test
    void helpShowsResolvedDefaultCaseStyle() {
        String usage = new CommandLine(new ConvertCommand()).getUsageMessage();

        // ヘルプは端末幅で折り返されるため、空白を除去してから検証する
        assertTrue(usage.replaceAll("\\s+", "").contains("既定値:camelCase"), usage);
    }

    @Test
    void argumentErrorIsReportedAsSingleLineWithoutStackTrace() {
        int exitCode = execute("--case", "not-a-case");

        assertEquals(1, exitCode);
        String err = errContent.toString(StandardCharsets.UTF_8);
        assertEquals(1, err.lines().count(), err);
        assertTrue(err.startsWith("エラー: 不正な--case値です"), err);
    }

    @Test
    void ioErrorIsReportedWithExceptionTypeAndWithoutStackTrace(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客\n", StandardCharsets.UTF_8);
        // 出力先にディレクトリを指定し、書き込みを失敗させる
        Path output = Files.createDirectory(tempDir.resolve("out"));

        int exitCode = execute("--output", output.toString(), input.toString());

        assertEquals(1, exitCode);
        String err = errContent.toString(StandardCharsets.UTF_8);
        assertEquals(1, err.lines().count(), err);
        // 例外の種類はOS・JDKの実装に依存する(macOS/LinuxではFileSystemException、WindowsではAccessDeniedException等)
        assertTrue(err.matches("(?s)エラー: \\w+Exception: .+"), err);
    }

    @Test
    void describeIncludesTheCauseChain() {
        Exception e = new PhysicalNameConversionException("辞書ファイル(CSV形式)の読み込みに失敗しました: a.csv",
                new java.nio.file.AccessDeniedException("a.csv"));

        assertEquals("辞書ファイル(CSV形式)の読み込みに失敗しました: a.csv (原因: AccessDeniedException: a.csv)",
                ConvertCommand.describe(e));
    }

    @Test
    void describeFallsBackToExceptionTypeWhenMessageIsMissing() {
        assertEquals("IOException", ConvertCommand.describe(new IOException()));
    }

    @Test
    void returnsNonZeroExitCodeWhenInputFileMissing(@TempDir Path tempDir) {
        Path missing = tempDir.resolve("missing.txt");

        int exitCode = execute("--case", "camelCase", missing.toString());

        assertEquals(1, exitCode);
        assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("入力ファイルが見つかりません"));
    }

    @Test
    void returnsNonZeroExitCodeWhenDictionaryFileMissing(@TempDir Path tempDir) {
        Path missing = tempDir.resolve("missing.properties");

        int exitCode = execute("--dictionary", missing.toString(), "--case", "camelCase");

        assertEquals(1, exitCode);
        assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("辞書ファイルが見つかりません"));
    }

    @Test
    void returnsNonZeroExitCodeForInvalidCaseValue(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客\n", StandardCharsets.UTF_8);

        int exitCode = execute("--case", "not-a-case", input.toString());

        assertEquals(1, exitCode);
        assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("不正な--case値です"));
    }

    @Test
    void returnsNonZeroExitCodeForUnsupportedDictionaryExtension(@TempDir Path tempDir) throws IOException {
        Path dictionary = tempDir.resolve("dict.txt");
        Files.writeString(dictionary, "顧客=customer\n", StandardCharsets.UTF_8);

        int exitCode = execute("--dictionary", dictionary.toString(), "--case", "camelCase");

        assertEquals(1, exitCode);
        assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("サポートされない辞書ファイル形式です"));
    }

    @Test
    void convertsWithCsvDictionaryAlone(@TempDir Path tempDir) throws IOException {
        Path csv = tempDir.resolve("dict.csv");
        Files.writeString(csv, "顧客,customer\n", StandardCharsets.UTF_8);
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        int exitCode = execute("--dictionary", csv.toString(), "--output", output.toString(), input.toString());

        assertEquals(0, exitCode);
        assertEquals("顧客\tcustomer" + "\n", Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void convertsWithTsvDictionaryAlone(@TempDir Path tempDir) throws IOException {
        Path tsv = tempDir.resolve("dict.tsv");
        Files.writeString(tsv, "顧客\tcustomer\n", StandardCharsets.UTF_8);
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        int exitCode = execute("--dictionary", tsv.toString(), "--output", output.toString(), input.toString());

        assertEquals(0, exitCode);
        assertEquals("顧客\tcustomer" + "\n", Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void helpIsPrintedToStandardOutputWithExitCode0() {
        CommandLine commandLine = new CommandLine(new ConvertCommand());
        StringWriter out = new StringWriter();
        commandLine.setOut(new PrintWriter(out, true));

        int exitCode = commandLine.execute("--help");

        assertEquals(0, exitCode);
        String usage = out.toString();
        assertTrue(usage.startsWith("Usage: pnamegen"), usage);
        assertTrue(usage.contains("--case"), usage);
        assertEquals("", errContent.toString(StandardCharsets.UTF_8));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-V", "--version"})
    void versionIsPrintedToStandardOutputWithExitCode0(String option) {
        CommandLine commandLine = new CommandLine(new ConvertCommand());
        StringWriter out = new StringWriter();
        commandLine.setOut(new PrintWriter(out, true));

        int exitCode = commandLine.execute(option);

        assertEquals(0, exitCode);
        // バージョンはビルド時にGradleのプロジェクトのバージョン(gradle.properties)から埋め込まれる
        assertEquals("pnamegen " + VersionProvider.version(), out.toString().strip());
        assertTrue(VersionProvider.version().matches("\\d+\\.\\d+\\.\\d+.*"), VersionProvider.version());
        assertEquals("", errContent.toString(StandardCharsets.UTF_8));
    }

    @Test
    void conversionErrorIsReportedAsSingleLine(@TempDir Path tempDir) throws IOException {
        // UTF-8として解釈できないShift_JISの辞書ファイルで、辞書の読み込み(変換エラー)を失敗させる
        Path csv = tempDir.resolve("dict.csv");
        Files.writeString(csv, "顧客,customer\n", java.nio.charset.Charset.forName("Shift_JIS"));
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("out.txt");

        int exitCode = execute("--dictionary", csv.toString(), "--output", output.toString(), input.toString());

        assertEquals(1, exitCode);
        String err = errContent.toString(StandardCharsets.UTF_8);
        assertEquals(1, err.lines().count(), err);
        assertTrue(err.startsWith("エラー: 辞書ファイル(CSV形式)にUTF-8として解釈できないバイト列があります(1行目)"), err);
    }

    @Test
    void invalidDefaultCaseStyleFromSystemPropertyIsReportedAsArgumentError(@TempDir Path tempDir)
            throws IOException {
        Path input = tempDir.resolve("in.txt");
        Files.writeString(input, "顧客\n", StandardCharsets.UTF_8);

        String original = System.getProperty(ConvertCommand.DEFAULT_CASE_PROPERTY);
        System.setProperty(ConvertCommand.DEFAULT_CASE_PROPERTY, "bogus");
        try {
            int exitCode = execute(input.toString());

            assertEquals(1, exitCode);
            String err = errContent.toString(StandardCharsets.UTF_8);
            assertEquals(1, err.lines().count(), err);
            assertTrue(err.startsWith("エラー: 不正な--case値です"), err);
            assertTrue(err.contains("bogus"), err);
        } finally {
            if (original == null) {
                System.clearProperty(ConvertCommand.DEFAULT_CASE_PROPERTY);
            } else {
                System.setProperty(ConvertCommand.DEFAULT_CASE_PROPERTY, original);
            }
        }
    }

    @Test
    void dictionaryErrorIsReportedFirstWhenSeveralArgumentsAreInvalid(@TempDir Path tempDir) {
        Path missingDictionary = tempDir.resolve("missing.properties");
        Path missingInput = tempDir.resolve("missing.txt");

        int exitCode = execute("--dictionary", missingDictionary.toString(), "--case", "not-a-case",
                missingInput.toString());

        // 辞書ファイル → 入力ファイル → --case の順に検証し、最初の誤りのみを報告する
        assertEquals(1, exitCode);
        String err = errContent.toString(StandardCharsets.UTF_8);
        assertEquals(1, err.lines().count(), err);
        assertTrue(err.startsWith("エラー: 辞書ファイルが見つかりません"), err);
        assertFalse(err.contains("入力ファイルが見つかりません"), err);
        assertFalse(err.contains("不正な--case値です"), err);
    }

    @Test
    void inputFileErrorIsReportedBeforeInvalidCaseValue(@TempDir Path tempDir) {
        Path missingInput = tempDir.resolve("missing.txt");

        int exitCode = execute("--case", "not-a-case", missingInput.toString());

        assertEquals(1, exitCode);
        String err = errContent.toString(StandardCharsets.UTF_8);
        assertEquals(1, err.lines().count(), err);
        assertTrue(err.startsWith("エラー: 入力ファイルが見つかりません"), err);
    }

    @Test
    void describeFollowsAtMostTenCauses() {
        Throwable e = new IOException("e15");
        for (int i = 14; i >= 0; i--) {
            e = new IOException("e" + i, e);
        }

        String described = ConvertCommand.describe(e);

        assertEquals(10, countCauseParts(described), described);
        assertTrue(described.startsWith("IOException: e0 (原因: IOException: e1)"), described);
        assertTrue(described.endsWith("(原因: IOException: e10)"), described);
    }

    @Test
    void describeTerminatesOnCyclicCauseChain() {
        IOException a = new IOException("A");
        IOException b = new IOException("B");
        a.initCause(b);
        b.initCause(a);

        String described = ConvertCommand.describe(a);

        assertEquals(10, countCauseParts(described), described);
        assertTrue(described.startsWith("IOException: A (原因: IOException: B) (原因: IOException: A)"), described);
    }

    @Test
    void describeFallsBackToExceptionTypeWhenUserFacingMessageIsEmpty() {
        assertEquals("IllegalArgumentException", ConvertCommand.describe(new IllegalArgumentException("")));
    }

    private static long countCauseParts(String described) {
        return Pattern.compile("\\(原因: ").matcher(described).results().count();
    }
}
