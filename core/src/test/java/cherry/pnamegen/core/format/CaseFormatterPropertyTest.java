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

package cherry.pnamegen.core.format;

import cherry.pnamegen.core.CaseStyle;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.NotEmpty;
import net.jqwik.api.constraints.Size;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CaseFormatterPropertyTest {

    private final CaseFormatter formatter = new CaseFormatter();

    @Property
    void lowerCamelCaseNeverStartsWithUppercase(
            @ForAll @Size(min = 1, max = 5) List<@AlphaChars @NotEmpty String> words) {
        String result = formatter.format(words, CaseStyle.LOWER_CAMEL_CASE);
        assertFalse(result.isEmpty());
        assertFalse(Character.isUpperCase(result.charAt(0)));
    }

    @Property
    void upperCamelCaseAlwaysStartsWithUppercase(
            @ForAll @Size(min = 1, max = 5) List<@AlphaChars @NotEmpty String> words) {
        String result = formatter.format(words, CaseStyle.UPPER_CAMEL_CASE);
        assertFalse(result.isEmpty());
        assertTrue(Character.isUpperCase(result.charAt(0)));
    }

    @Property
    void screamingSnakeCaseIsUppercaseOfSnakeCase(
            @ForAll @Size(min = 1, max = 5) List<@AlphaChars @NotEmpty String> words) {
        String snake = formatter.format(words, CaseStyle.SNAKE_CASE);
        String screaming = formatter.format(words, CaseStyle.SCREAMING_SNAKE_CASE);
        assertEquals(snake.toUpperCase(Locale.ROOT), screaming);
    }

    @Property
    void screamingKebabCaseIsUppercaseOfKebabCase(
            @ForAll @Size(min = 1, max = 5) List<@AlphaChars @NotEmpty String> words) {
        String kebab = formatter.format(words, CaseStyle.KEBAB_CASE);
        String screaming = formatter.format(words, CaseStyle.SCREAMING_KEBAB_CASE);
        assertEquals(kebab.toUpperCase(Locale.ROOT), screaming);
    }

    @Property
    void snakeCaseContainsOnlyLowercaseLettersAndUnderscore(
            @ForAll @Size(min = 1, max = 5) List<@AlphaChars @NotEmpty String> words) {
        String result = formatter.format(words, CaseStyle.SNAKE_CASE);
        assertTrue(result.matches("[a-z_]+"));
    }

    @Property
    void kebabCaseContainsOnlyLowercaseLettersAndHyphen(
            @ForAll @Size(min = 1, max = 5) List<@AlphaChars @NotEmpty String> words) {
        String result = formatter.format(words, CaseStyle.KEBAB_CASE);
        assertTrue(result.matches("[a-z-]+"));
    }
}
