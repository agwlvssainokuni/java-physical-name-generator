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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * cliを別プロセスとして起動し、標準入出力・環境変数・終了コードを含めて検証する
 * (標準入力・環境変数はテストを実行しているJVMの中では差し替えられないため)。
 */
class CliProcessTest {

    private record Result(int exitCode, String stdout, String stderr) {
    }

    private static Result run(String stdin, Map<String, String> env, List<String> jvmOptions, String... args)
            throws IOException, InterruptedException {
        return run(stdin.getBytes(StandardCharsets.UTF_8), env, jvmOptions, args);
    }

    private static Result run(byte[] stdin, Map<String, String> env, List<String> jvmOptions, String... args)
            throws IOException, InterruptedException {
        List<String> command = new ArrayList<>();
        command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        command.addAll(jvmOptions);
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add(PnamegenCliApplication.class.getName());
        command.addAll(List.of(args));

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.environment().remove(ConvertCommand.DEFAULT_CASE_ENV);
        builder.environment().remove(ConvertCommand.DEFAULT_DICTIONARY_ENV);
        builder.environment().putAll(env);
        Process process = builder.start();
        try (var in = process.getOutputStream()) {
            in.write(stdin);
        }
        String stdout = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        String stderr = new String(process.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(process.waitFor(60, TimeUnit.SECONDS), "cliが時間内に終了しない");
        return new Result(process.exitValue(), stdout, stderr);
    }

    @Test
    void convertsStandardInputToStandardOutput() throws Exception {
        Result result = run("顧客名\n検索機能\n", Map.of(), List.of());

        assertEquals(0, result.exitCode());
        assertEquals("顧客名\tkokyakumei" + "\n"
                + "検索機能\tkensakuKinou" + "\n", result.stdout());
        assertEquals("", result.stderr());
    }

    @Test
    void defaultCaseStyleCanBeChangedByEnvironmentVariable() throws Exception {
        Result result = run("検索機能\n", Map.of(ConvertCommand.DEFAULT_CASE_ENV, "snake_case"), List.of());

        assertEquals(0, result.exitCode());
        assertEquals("検索機能\tkensaku_kinou" + "\n", result.stdout());
    }

    @Test
    void systemPropertyTakesPrecedenceOverEnvironmentVariable() throws Exception {
        Result result = run("検索機能\n", Map.of(ConvertCommand.DEFAULT_CASE_ENV, "snake_case"),
                List.of("-D" + ConvertCommand.DEFAULT_CASE_PROPERTY + "=kebab-case"));

        assertEquals(0, result.exitCode());
        assertEquals("検索機能\tkensaku-kinou" + "\n", result.stdout());
    }

    @Test
    void caseOptionTakesPrecedenceOverEnvironmentVariable() throws Exception {
        Result result = run("検索機能\n", Map.of(ConvertCommand.DEFAULT_CASE_ENV, "snake_case"), List.of(),
                "--case", "CamelCase");

        assertEquals(0, result.exitCode());
        assertEquals("検索機能\tKensakuKinou" + "\n", result.stdout());
    }

    @Test
    void dictionaryCanBeGivenByEnvironmentVariable(@TempDir Path tempDir) throws Exception {
        Path first = tempDir.resolve("first.properties");
        Files.writeString(first, "顧客=client\n", StandardCharsets.UTF_8);
        Path second = tempDir.resolve("second.csv");
        Files.writeString(second, "顧客,customer\n名,name\n", StandardCharsets.UTF_8);

        Result result = run("顧客名\n", Map.of(ConvertCommand.DEFAULT_DICTIONARY_ENV, first + "," + second), List.of());

        assertEquals(0, result.exitCode(), result.stderr());
        assertEquals("顧客名\tclientName" + "\n", result.stdout());
    }

    @Test
    void dictionaryOptionTakesPrecedenceOverEnvironmentVariable(@TempDir Path tempDir) throws Exception {
        Path dictionary = tempDir.resolve("basic.properties");
        Files.writeString(dictionary, "顧客=customer\n名=name\n", StandardCharsets.UTF_8);

        Result result = run("顧客名\n",
                Map.of(ConvertCommand.DEFAULT_DICTIONARY_ENV, tempDir.resolve("missing.properties").toString()),
                List.of(), "--dictionary", dictionary.toString());

        assertEquals(0, result.exitCode(), result.stderr());
        assertEquals("顧客名\tcustomerName" + "\n", result.stdout());
    }

    @Test
    void dictionarySystemPropertyTakesPrecedenceOverEnvironmentVariable(@TempDir Path tempDir) throws Exception {
        Path dictionary = tempDir.resolve("basic.properties");
        Files.writeString(dictionary, "顧客=customer\n名=name\n", StandardCharsets.UTF_8);

        Result result = run("顧客名\n",
                Map.of(ConvertCommand.DEFAULT_DICTIONARY_ENV, tempDir.resolve("missing.properties").toString()),
                List.of("-D" + ConvertCommand.DEFAULT_DICTIONARY_PROPERTY + "=" + dictionary));

        assertEquals(0, result.exitCode(), result.stderr());
        assertEquals("顧客名\tcustomerName" + "\n", result.stdout());
    }

    @Test
    void emptyDictionaryEnvironmentVariableMeansNoDictionary() throws Exception {
        Result result = run("顧客名\n", Map.of(ConvertCommand.DEFAULT_DICTIONARY_ENV, ""), List.of());

        assertEquals(0, result.exitCode(), result.stderr());
        assertEquals("顧客名\tkokyakumei" + "\n", result.stdout());
    }

    @Test
    void errorIsReportedOnStandardErrorWithExitCode1AndNothingOnStandardOutput() throws Exception {
        Result result = run("検索機能\n", Map.of(), List.of(), "--case", "bogus");

        assertEquals(1, result.exitCode());
        assertEquals("", result.stdout());
        assertEquals(1, result.stderr().lines().count(), result.stderr());
        assertTrue(result.stderr().startsWith("エラー: 不正な--case値です"), result.stderr());
    }

    @Test
    void writesToOutputFileInsteadOfStandardOutput(@TempDir Path tempDir) throws Exception {
        Path output = tempDir.resolve("out.tsv");

        Result result = run("検索機能\n", Map.of(), List.of(), "--output", output.toString());

        assertEquals(0, result.exitCode());
        assertEquals("", result.stdout());
        assertEquals("検索機能\tkensakuKinou" + "\n", Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void stackTraceIsShownOnStandardErrorOnlyAtDebugLogLevel() throws Exception {
        Result result = run("検索機能\n", Map.of(), List.of("-Dorg.slf4j.simpleLogger.defaultLogLevel=debug"),
                "--case", "bogus");

        assertEquals(1, result.exitCode());
        assertEquals("", result.stdout());
        List<String> lines = result.stderr().lines().toList();
        assertTrue(lines.getFirst().startsWith("エラー: 不正な--case値です"), result.stderr());
        assertTrue(lines.stream().anyMatch(line -> line.contains("IllegalArgumentException")), result.stderr());
        assertTrue(lines.stream().anyMatch(line -> line.matches("\\s+at .+")), result.stderr());
    }

    @Test
    void helpIsPrintedToStandardOutputWithExitCode0() throws Exception {
        Result result = run("", Map.of(), List.of(), "--help");

        assertEquals(0, result.exitCode());
        assertTrue(result.stdout().startsWith("Usage: pnamegen"), result.stdout());
        assertTrue(result.stdout().contains("--case"), result.stdout());
        assertEquals("", result.stderr());
    }

    @Test
    void versionIsPrintedToStandardOutputWithExitCode0() throws Exception {
        Result result = run("", Map.of(), List.of(), "-V");

        assertEquals(0, result.exitCode());
        assertTrue(result.stdout().strip().matches("pnamegen \\d+\\.\\d+\\.\\d+.*"), result.stdout());
        assertEquals("", result.stderr());
    }

    @Test
    void rejectsNonUtf8StandardInputInsteadOfConvertingGarbledText() throws Exception {
        // Shift_JISの標準入力を文字化けしたまま変換せず、エラーとする
        Result result = run("顧客名\n検索\n".getBytes(Charset.forName("Shift_JIS")), Map.of(), List.of());

        assertEquals(1, result.exitCode());
        assertEquals("", result.stdout());
        assertEquals("エラー: 標準入力にUTF-8として解釈できないバイト列があります(1行目)。文字コードをUTF-8にしてください",
                result.stderr().strip());
    }

    @Test
    void skipsLeadingByteOrderMarkOfStandardInput() throws Exception {
        Result result = run("\uFEFF検索\n", Map.of(), List.of());

        assertEquals(0, result.exitCode());
        assertEquals("検索\tkensaku\n", result.stdout());
    }
}
