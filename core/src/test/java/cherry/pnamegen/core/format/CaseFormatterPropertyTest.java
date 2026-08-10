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
