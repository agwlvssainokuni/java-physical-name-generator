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

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaCodeUnit;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.module.ModuleDescriptor;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.codeUnits;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * coreモジュールのパッケージ構成と依存関係の規約を検証する。
 * <ul>
 * <li>公開API: {@code cherry.pnamegen.core}、{@code cherry.pnamegen.core.dictionary}</li>
 * <li>内部実装: {@code lookup}、{@code segment}、{@code translate}、{@code format}、{@code text}</li>
 * </ul>
 */
class ArchitectureTest {

    private static final String ROOT = "cherry.pnamegen.core";
    private static final String DICTIONARY = "cherry.pnamegen.core.dictionary..";
    private static final String LOOKUP = "cherry.pnamegen.core.lookup..";
    private static final String SEGMENT = "cherry.pnamegen.core.segment..";
    private static final String TRANSLATE = "cherry.pnamegen.core.translate..";
    private static final String FORMAT = "cherry.pnamegen.core.format..";
    private static final String TEXT = "cherry.pnamegen.core.text..";

    /** どのパッケージからも利用してよい依存先(標準ライブラリ、null安全性の注釈)。 */
    private static final String JAVA = "java..";
    private static final String JSPECIFY = "org.jspecify..";

    private static final JavaClasses CORE = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(ROOT);

    @Test
    void publicApiPackageDependsOnlyOnCoreAndStandardLibrary() {
        classes().that().resideInAPackage(ROOT)
                .should().onlyDependOnClassesThat().resideInAnyPackage(ROOT + "..", JAVA, JSPECIFY)
                .check(CORE);
    }

    @Test
    void dictionaryPackageDoesNotDependOnInternalPackages() {
        classes().that().resideInAPackage(DICTIONARY)
                .should().onlyDependOnClassesThat().resideInAnyPackage(DICTIONARY, ROOT, JAVA, JSPECIFY)
                .because("公開APIである辞書パッケージは、内部実装に依存してはならない")
                .check(CORE);
    }

    @Test
    void lookupPackageDependsOnlyOnDictionaryAndText() {
        classes().that().resideInAPackage(LOOKUP)
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage(LOOKUP, DICTIONARY, TEXT, JAVA, JSPECIFY, "org.slf4j..")
                .check(CORE);
    }

    @Test
    void segmentPackageDependsOnlyOnLookupDictionaryAndText() {
        classes().that().resideInAPackage(SEGMENT)
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage(SEGMENT, LOOKUP, DICTIONARY, TEXT, JAVA, JSPECIFY)
                .check(CORE);
    }

    @Test
    void translatePackageDependsOnlyOnSegmentTextAndKuromoji() {
        classes().that().resideInAPackage(TRANSLATE)
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage(TRANSLATE, SEGMENT, DICTIONARY, TEXT, ROOT, JAVA, JSPECIFY,
                        "com.atilika.kuromoji..", "com.ibm.icu..")
                .because("形態素解析(Kuromoji)・翻字(ICU4J)のライブラリへの依存はtranslateパッケージに閉じ込める")
                .check(CORE);
    }

    @Test
    void formatPackageDependsOnlyOnRoot() {
        classes().that().resideInAPackage(FORMAT)
                .should().onlyDependOnClassesThat().resideInAnyPackage(FORMAT, ROOT, JAVA, JSPECIFY)
                .check(CORE);
    }

    @Test
    void textPackageIsALeaf() {
        classes().that().resideInAPackage(TEXT)
                .should().onlyDependOnClassesThat().resideInAnyPackage(TEXT, JAVA, JSPECIFY)
                .because("文字種の判定・変換は、他のどのパッケージにも依存しない最下層のユーティリティである")
                .check(CORE);
    }

    /**
     * サブパッケージ間に循環依存がない。ルートパッケージ({@code cherry.pnamegen.core})は対象外とする:
     * ルートは公開APIとして、変換処理の入口({@code PhysicalNameConverter})と、内部実装が共通に用いる型
     * ({@code CaseStyle}、{@code ConversionResult}、{@code PhysicalNameConversionException})を併せ持つ。そのため、入口→内部実装と
     * 内部実装→共通の型の相互依存は設計上許容する(各パッケージの依存先は個別のルールで制限している)。
     */
    @Test
    void subpackagesAreFreeOfCycles() {
        slices().matching("cherry.pnamegen.core.(*)..")
                .should().beFreeOfCycles()
                .check(CORE);
    }

    @Test
    void publicApiDoesNotExposeInternalTypes() {
        codeUnits().that().arePublic()
                .and().areDeclaredInClassesThat().arePublic()
                .and().areDeclaredInClassesThat().resideInAnyPackage(ROOT, DICTIONARY)
                .should(notExposeTypesResidingIn(LOOKUP, SEGMENT, TRANSLATE, FORMAT, TEXT))
                .because("内部パッケージはmodule-infoで公開していないため、公開APIのシグネチャに現れてはならない")
                .check(CORE);
    }

    /**
     * 戻り値・引数の型(型引数を含む。例: {@code List<Segment>}の{@code Segment})に、指定パッケージの型を含まない。
     */
    private static ArchCondition<JavaCodeUnit> notExposeTypesResidingIn(String... packageIdentifiers) {
        DescribedPredicate<JavaClass> internal = resideInAnyPackage(packageIdentifiers);
        return new ArchCondition<>("not expose types residing in " + String.join(", ", packageIdentifiers)) {
            @Override
            public void check(JavaCodeUnit codeUnit, ConditionEvents events) {
                Stream.concat(Stream.of(codeUnit.getReturnType()), codeUnit.getParameterTypes().stream())
                        .flatMap(type -> type.getAllInvolvedRawTypes().stream())
                        .filter(internal)
                        .distinct()
                        .forEach(type -> events.add(SimpleConditionEvent.violated(codeUnit,
                                codeUnit.getFullName() + " exposes internal type " + type.getName())));
            }
        };
    }

    @Test
    void moduleDescriptorExportsOnlyThePublicApiPackages() throws IOException {
        ModuleDescriptor descriptor = ModuleDescriptors.of(PhysicalNameConverter.class);

        assertEquals("cherry.pnamegen.core", descriptor.name());
        assertEquals(Set.of(ROOT, "cherry.pnamegen.core.dictionary"),
                descriptor.exports().stream().map(ModuleDescriptor.Exports::source).collect(Collectors.toSet()));
        // 公開範囲を限定しないexports(特定のモジュールへのexportsではない)であること
        assertTrue(descriptor.exports().stream().noneMatch(ModuleDescriptor.Exports::isQualified));
        assertTrue(descriptor.opens().isEmpty(), () -> "opens: " + descriptor.opens());
    }
}
