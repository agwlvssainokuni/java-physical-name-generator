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

import cherry.pnamegen.core.CaseStyle;
import cherry.pnamegen.core.PhysicalNameConverter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * エントリポイントと同じ手順(コマンドライン引数の読み替え → 起動)で、cliと共通の{@code --dictionary}により
 * 辞書ファイルを指定できることを検証する。
 */
class PnamegenWebApplicationTest {

    private static Path first;

    private static Path second;

    @BeforeAll
    static void createDictionaries() throws IOException {
        first = Files.createTempFile("pnamegen-first-", ".properties");
        Files.writeString(first, "顧客=client\n", StandardCharsets.UTF_8);
        second = Files.createTempFile("pnamegen-second-", ".csv");
        Files.writeString(second, "顧客,customer\n名,name\n", StandardCharsets.UTF_8);
    }

    @AfterAll
    static void deleteDictionaries() throws IOException {
        Files.deleteIfExists(first);
        Files.deleteIfExists(second);
    }

    @Test
    void loadsDictionariesGivenByRepeatedDictionaryOptionsInPriorityOrder() {
        assertConversion("clientName", "--dictionary=" + first, "--dictionary", second.toString());
    }

    @Test
    void loadsDictionariesGivenAsCommaSeparatedDictionaryOption() {
        assertConversion("customerName", "--dictionary=" + second + "," + first);
    }

    private static void assertConversion(String expected, String... dictionaryArgs) {
        String[] args = new String[dictionaryArgs.length + 2];
        args[0] = "--server.port=0";
        args[1] = "--management.server.port=0";
        System.arraycopy(dictionaryArgs, 0, args, 2, dictionaryArgs.length);
        try (ConfigurableApplicationContext context =
                     SpringApplication.run(PnamegenWebApplication.class, CommandLineAliases.apply(args))) {
            PhysicalNameConverter converter = context.getBean(PhysicalNameConverter.class);
            assertEquals(expected, converter.convert("顧客名", CaseStyle.LOWER_CAMEL_CASE));
        }
    }
}
