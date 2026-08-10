package cherry.pnamegen.core;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CaseStyleTokensTest {

    @Test
    void resolvesAllSixTokens() {
        assertEquals(Optional.of(CaseStyle.LOWER_CAMEL_CASE), CaseStyleTokens.resolve("camelCase"));
        assertEquals(Optional.of(CaseStyle.UPPER_CAMEL_CASE), CaseStyleTokens.resolve("CamelCase"));
        assertEquals(Optional.of(CaseStyle.SNAKE_CASE), CaseStyleTokens.resolve("snake_case"));
        assertEquals(Optional.of(CaseStyle.SCREAMING_SNAKE_CASE), CaseStyleTokens.resolve("SNAKE_CASE"));
        assertEquals(Optional.of(CaseStyle.KEBAB_CASE), CaseStyleTokens.resolve("kebab-case"));
        assertEquals(Optional.of(CaseStyle.SCREAMING_KEBAB_CASE), CaseStyleTokens.resolve("KEBAB-CASE"));
    }

    @Test
    void returnsEmptyForUnknownToken() {
        assertTrue(CaseStyleTokens.resolve("not-a-case").isEmpty());
    }
}
