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

import org.junit.jupiter.api.Test;
import picocli.CommandLine;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McpServerCommandTest {

    private static String execute(String option) {
        StringWriter out = new StringWriter();
        assertEquals(0, new CommandLine(new McpServerCommand()).setOut(new PrintWriter(out)).execute(option));
        return out.toString();
    }

    @Test
    void versionOptionShowsTheVersionEmbeddedAtBuildTime() {
        String output = execute("-V").strip();

        assertTrue(output.matches("pnamegen-mcp \\d+\\.\\d+\\.\\d+.*"), output);
        assertEquals("pnamegen-mcp " + VersionProvider.version(), output);
    }

    @Test
    void helpOptionShowsUsage() {
        String output = execute("--help");

        assertTrue(output.startsWith("Usage: pnamegen-mcp "), output);
        assertTrue(output.contains("--dictionary=<dictionaryFile>"), output);
    }

    @Test
    void outputOfOthersToStandardOutputIsRedirectedToStandardErrorOnceTheServerIsStarted() {
        InputStream in = System.in;
        PrintStream out = System.out;
        PrintStream err = System.err;
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(new byte[0]));
            System.setOut(new PrintStream(outBytes, true, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(errBytes, true, StandardCharsets.UTF_8));

            assertEquals(0, new CommandLine(new McpServerCommand()).execute("--dictionary", ""));
            System.out.print("ライブラリの出力");

            assertEquals("", outBytes.toString(StandardCharsets.UTF_8));
            assertEquals("ライブラリの出力", errBytes.toString(StandardCharsets.UTF_8));
        } finally {
            System.setIn(in);
            System.setOut(out);
            System.setErr(err);
        }
    }
}
