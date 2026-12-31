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

package cherry.pnamegen.core;

import cherry.pnamegen.core.dictionary.DictionaryEntry;
import cherry.pnamegen.core.dictionary.DictionarySource;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PhysicalNameConverterTest {

    private static PhysicalNameConverter converterWithSampleDictionary() {
        DictionarySource source = () -> List.of(
                new DictionaryEntry("顧客", "customer"),
                new DictionaryEntry("名", "name"),
                new DictionaryEntry("注文", "order"),
                new DictionaryEntry("日時", "date time"),
                new DictionaryEntry("ID", "ID"));
        return new PhysicalNameConverter(List.of(source));
    }

    @Test
    void convertsDictionaryMatchedWordsToAllSixCaseStyles() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertEquals("customerName", converter.convert("顧客名", CaseStyle.LOWER_CAMEL_CASE));
        assertEquals("CustomerName", converter.convert("顧客名", CaseStyle.UPPER_CAMEL_CASE));
        assertEquals("customer_name", converter.convert("顧客名", CaseStyle.SNAKE_CASE));
        assertEquals("CUSTOMER_NAME", converter.convert("顧客名", CaseStyle.SCREAMING_SNAKE_CASE));
        assertEquals("customer-name", converter.convert("顧客名", CaseStyle.KEBAB_CASE));
        assertEquals("CUSTOMER-NAME", converter.convert("顧客名", CaseStyle.SCREAMING_KEBAB_CASE));
    }

    @Test
    void splitsMultiWordTargetTermAcrossWords() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertEquals("orderDateTime", converter.convert("注文日時", CaseStyle.LOWER_CAMEL_CASE));
    }

    @Test
    void fallsBackToRomajiForUnknownJapaneseWord() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertEquals("kensaku", converter.convert("検索", CaseStyle.LOWER_CAMEL_CASE));
    }

    @Test
    void splitsUnknownJapaneseIntoWordsByMorpheme() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertEquals("kensakuKinou", converter.convert("検索機能", CaseStyle.LOWER_CAMEL_CASE));
        assertEquals("torihikisaki_tantousha", converter.convert("取引先担当者", CaseStyle.SNAKE_CASE));
        assertEquals("shouhin_kakaku", converter.convert("商品の価格", CaseStyle.SNAKE_CASE));
        // 辞書にヒットした語と、形態素で分けた語が混在する
        assertEquals("customerSaishuuKoushinDateTime", converter.convert("顧客最終更新日時", CaseStyle.LOWER_CAMEL_CASE));
    }

    @Test
    void keepsHiraganaOnlyWordsIntact() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertEquals("tegami", converter.convert("てがみ", CaseStyle.SNAKE_CASE));
        assertEquals("nimotsu", converter.convert("にもつ", CaseStyle.SNAKE_CASE));
    }

    @Test
    void dropsParticleBetweenDictionaryWords() {
        PhysicalNameConverter converter = new PhysicalNameConverter(List.of(() -> List.of(
                new DictionaryEntry("商品", "product"),
                new DictionaryEntry("価格", "price"))));

        assertEquals("product_price", converter.convert("商品の価格", CaseStyle.SNAKE_CASE));
    }

    @Test
    void treatsSpacesAndSymbolsAsWordBoundaries() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertEquals("tanka_en", converter.convert("単価(円)", CaseStyle.SNAKE_CASE));
        assertEquals("deeta_beesu", converter.convert("データ・ベース", CaseStyle.SNAKE_CASE));
        assertEquals("user_id", converter.convert("user.id", CaseStyle.SNAKE_CASE));
        assertEquals("tcp_ip", converter.convert("TCP/IP", CaseStyle.SNAKE_CASE));
        assertEquals("customerOrderId", converter.convert("顧客 注文-ID", CaseStyle.LOWER_CAMEL_CASE));
    }

    @Test
    void convertsNonAsciiLettersToAsciiWords() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertEquals("cafe", converter.convert("café", CaseStyle.SNAKE_CASE));
        assertEquals("zurich_eki", converter.convert("Zürich駅", CaseStyle.SNAKE_CASE));
        assertEquals("alpha_keisuu", converter.convert("α係数", CaseStyle.SNAKE_CASE));
        assertEquals("deltaT", converter.convert("ΔT", CaseStyle.LOWER_CAMEL_CASE));
        assertEquals("moskva_shiten", converter.convert("Москва支店", CaseStyle.SNAKE_CASE));
    }

    @Test
    void separatorOnlyInputProducesEmptyName() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertEquals("", converter.convert("（）・", CaseStyle.SNAKE_CASE));
    }

    @Test
    void convertWithDetailsReportsOriginOfEachPart() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        ConversionResult result = converter.convertWithDetails("顧客の検索(ＸＹ)日時", CaseStyle.SNAKE_CASE);

        assertEquals(new ConversionResult("顧客の検索(ＸＹ)日時", "customer_kensaku_xy_date_time", List.of(
                new ConversionResult.Part("顧客", List.of("customer"), ConversionResult.Origin.DICTIONARY),
                new ConversionResult.Part("検索", List.of("kensaku"), ConversionResult.Origin.ROMAJI),
                new ConversionResult.Part("ＸＹ", List.of("XY"), ConversionResult.Origin.ALPHANUMERIC),
                new ConversionResult.Part("日時", List.of("date", "time"), ConversionResult.Origin.DICTIONARY))), result);
    }

    @Test
    void convertWithDetailsOfEmptyInputHasNoParts() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertEquals(new ConversionResult("", "", List.of()),
                converter.convertWithDetails("", CaseStyle.SNAKE_CASE));
    }

    private static List<String> unregisteredTerms(String logicalName) {
        return converterWithSampleDictionary().convertWithDetails(logicalName, CaseStyle.SNAKE_CASE)
                .unregisteredTerms();
    }

    @Test
    void unregisteredTermsAreJapaneseWordsMissingFromDictionary() {
        // すべて辞書にある
        assertEquals(List.of(), unregisteredTerms("顧客名"));
        // 辞書にない語は、出現順に語の単位で得られる(助詞は含まない)
        assertEquals(List.of("検索", "機能"), unregisteredTerms("顧客の検索機能"));
        // 同じ語は1度だけ
        assertEquals(List.of("検索"), unregisteredTerms("検索・顧客・検索"));
        // 辞書にない英数字は含まない
        assertEquals(List.of("係数"), unregisteredTerms("α係数XY"));
        // 読みを推定できず物理名に現れない語も含む
        assertEquals(List.of("𠮷"), unregisteredTerms("𠮷顧客"));
    }

    @Test
    void convertLineAppendsPhysicalNameAfterDelimiter() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertEquals("顧客名,customerName", converter.convertLine("顧客名", CaseStyle.LOWER_CAMEL_CASE, ","));
    }

    @Test
    void convertLineOfEmptyNameIsDelimiterOnly() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertEquals("\t", converter.convertLine("", CaseStyle.LOWER_CAMEL_CASE, "\t"));
    }

    @Test
    void convertLinesKeepsOrderAndCount() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        List<String> lines = converter.convertLines(
                Stream.of("顧客名", "", "注文日時"), CaseStyle.SNAKE_CASE, "\t").toList();

        assertEquals(List.of("顧客名\tcustomer_name", "\t", "注文日時\torder_date_time"), lines);
    }

    @Test
    void emptyInputReturnsEmptyString() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertEquals("", converter.convert("", CaseStyle.LOWER_CAMEL_CASE));
    }

    @Test
    void reloadPicksUpChangesFromDictionarySource() {
        java.util.concurrent.atomic.AtomicReference<List<DictionaryEntry>> entries =
                new java.util.concurrent.atomic.AtomicReference<>(List.of());
        DictionarySource source = () -> entries.get();
        PhysicalNameConverter converter = new PhysicalNameConverter(List.of(source));

        assertEquals("kensaku", converter.convert("検索", CaseStyle.LOWER_CAMEL_CASE));

        entries.set(List.of(new DictionaryEntry("検索", "search")));
        converter.reload();

        assertEquals("search", converter.convert("検索", CaseStyle.LOWER_CAMEL_CASE));
    }

    @Test
    void earlierDictionarySourceWinsForTheSameTerm() {
        DictionarySource first = () -> List.of(new DictionaryEntry("名", "title"));
        DictionarySource second = () -> List.of(
                new DictionaryEntry("顧客", "customer"),
                new DictionaryEntry("名", "name"));
        PhysicalNameConverter converter = new PhysicalNameConverter(List.of(first, second));

        assertEquals("customerTitle", converter.convert("顧客名", CaseStyle.LOWER_CAMEL_CASE));
    }

    @Test
    void fullWidthInputMatchesHalfWidthDictionaryTerm() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertEquals("customerId", converter.convert("顧客ＩＤ", CaseStyle.LOWER_CAMEL_CASE));
    }

    @Test
    void appliesNonCamelCaseStylesToRomajiAndTransliteratedWords() {
        PhysicalNameConverter converter = converterWithSampleDictionary();

        assertEquals("KENSAKU-KINOU", converter.convert("検索機能", CaseStyle.SCREAMING_KEBAB_CASE));
        assertEquals("KensakuKinou", converter.convert("検索機能", CaseStyle.UPPER_CAMEL_CASE));
        assertEquals("ALPHA_KEISUU", converter.convert("α係数", CaseStyle.SCREAMING_SNAKE_CASE));
        assertEquals("zurich-eki", converter.convert("Zürich駅", CaseStyle.KEBAB_CASE));
    }

    @Test
    void convertLinesIsLazy() {
        PhysicalNameConverter converter = converterWithSampleDictionary();
        AtomicInteger pulled = new AtomicInteger();

        Stream<String> lines = converter.convertLines(
                Stream.of("顧客名", "注文日時").peek(name -> pulled.incrementAndGet()), CaseStyle.SNAKE_CASE, "\t");

        // 終端操作を呼び出すまでは、論理名の取り出し(変換)は行われない
        assertEquals(0, pulled.get());
        assertEquals(List.of("顧客名\tcustomer_name", "注文日時\torder_date_time"), lines.toList());
        assertEquals(2, pulled.get());
    }
}
