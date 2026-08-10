package cherry.pnamegen.web;

import cherry.pnamegen.core.CaseStyle;
import cherry.pnamegen.core.PhysicalNameConverter;
import cherry.pnamegen.core.dictionary.DictionaryEntry;
import cherry.pnamegen.core.dictionary.DictionarySource;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link ConvertFormController}の変換ロジック({@code convertAll}/{@code resolveDelimiter})を、
 * Springコンテキストを起動せずに直接検証する例示ベーステスト。
 */
class ConvertFormControllerLogicTest {

    private static ConvertFormController controller() {
        DictionarySource source = () -> List.of(new DictionaryEntry("顧客", "customer", 0));
        return new ConvertFormController(new PhysicalNameConverter(List.of(source)));
    }

    @Test
    void emptyDelimiterResolvesToTab() {
        assertEquals("\t", controller().resolveDelimiter(""));
    }

    @Test
    void nonEmptyDelimiterIsKeptAsIs() {
        assertEquals(",", controller().resolveDelimiter(","));
    }

    @Test
    void convertsMultipleLinesJoinedByLineSeparator() {
        String result = controller().convertAll("顧客\n検索", ",", CaseStyle.LOWER_CAMEL_CASE);
        assertEquals("顧客,customer" + System.lineSeparator() + "検索,kensaku", result);
    }
}
