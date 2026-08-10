package cherry.pnamegen.web;

import cherry.pnamegen.core.CaseStyle;
import cherry.pnamegen.core.PhysicalNameConverter;
import cherry.pnamegen.core.dictionary.DictionaryEntry;
import cherry.pnamegen.core.dictionary.DictionarySource;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 出力行が「元の行+区切り文字+物理名」の形式になるという不変条件を検証する(BR-web-6、NFR設計での限定PBT適用)。
 */
class ConvertFormControllerPropertyTest {

    private static PhysicalNameConverter converter() {
        DictionarySource source = () -> List.of(new DictionaryEntry("顧客", "customer", 0));
        return new PhysicalNameConverter(List.of(source));
    }

    private final ConvertFormController controller = new ConvertFormController(converter());

    @Provide
    Arbitrary<String> singleLineLogicalName() {
        return Arbitraries.strings().withChars("顧客名検索abcABC123").ofMinLength(1).ofMaxLength(10);
    }

    @Provide
    Arbitrary<String> delimiter() {
        return Arbitraries.of(",", "\t", ";", "|");
    }

    @Property
    void outputLineIsOriginalPlusDelimiterPlusPhysicalName(
            @ForAll("singleLineLogicalName") String logicalName,
            @ForAll("delimiter") String delimiter) {
        String result = controller.convertAll(logicalName, delimiter, CaseStyle.LOWER_CAMEL_CASE);
        String expectedPhysicalName = converter().convert(logicalName, CaseStyle.LOWER_CAMEL_CASE);
        assertEquals(logicalName + delimiter + expectedPhysicalName, result);
    }
}
