package cherry.pnamegen.core.format;

import cherry.pnamegen.core.CaseStyle;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CaseFormatterTest {

    private final CaseFormatter formatter = new CaseFormatter();
    private final List<String> words = List.of("customer", "name");

    @Test
    void formatsLowerCamelCase() {
        assertEquals("customerName", formatter.format(words, CaseStyle.LOWER_CAMEL_CASE));
    }

    @Test
    void formatsUpperCamelCase() {
        assertEquals("CustomerName", formatter.format(words, CaseStyle.UPPER_CAMEL_CASE));
    }

    @Test
    void formatsSnakeCase() {
        assertEquals("customer_name", formatter.format(words, CaseStyle.SNAKE_CASE));
    }

    @Test
    void formatsScreamingSnakeCase() {
        assertEquals("CUSTOMER_NAME", formatter.format(words, CaseStyle.SCREAMING_SNAKE_CASE));
    }

    @Test
    void formatsKebabCase() {
        assertEquals("customer-name", formatter.format(words, CaseStyle.KEBAB_CASE));
    }

    @Test
    void formatsScreamingKebabCase() {
        assertEquals("CUSTOMER-NAME", formatter.format(words, CaseStyle.SCREAMING_KEBAB_CASE));
    }

    @Test
    void returnsEmptyStringForEmptyWordList() {
        assertEquals("", formatter.format(List.of(), CaseStyle.LOWER_CAMEL_CASE));
    }
}
