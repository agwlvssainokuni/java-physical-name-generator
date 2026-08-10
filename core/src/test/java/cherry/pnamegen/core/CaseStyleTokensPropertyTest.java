package cherry.pnamegen.core;

import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CaseStyleTokensPropertyTest {

    private static final Map<String, CaseStyle> EXPECTED = Map.of(
            "camelCase", CaseStyle.LOWER_CAMEL_CASE,
            "CamelCase", CaseStyle.UPPER_CAMEL_CASE,
            "snake_case", CaseStyle.SNAKE_CASE,
            "SNAKE_CASE", CaseStyle.SCREAMING_SNAKE_CASE,
            "kebab-case", CaseStyle.KEBAB_CASE,
            "KEBAB-CASE", CaseStyle.SCREAMING_KEBAB_CASE);

    @Provide
    Arbitrary<String> validCaseToken() {
        return Arbitraries.of(EXPECTED.keySet());
    }

    @Property
    void everyValidTokenResolvesToExpectedCaseStyle(@ForAll("validCaseToken") String token) {
        assertEquals(Optional.of(EXPECTED.get(token)), CaseStyleTokens.resolve(token));
    }

    @Property
    void unknownTokensResolveToEmpty(@ForAll String randomToken) {
        if (EXPECTED.containsKey(randomToken)) {
            return;
        }
        assertEquals(Optional.empty(), CaseStyleTokens.resolve(randomToken));
    }
}
