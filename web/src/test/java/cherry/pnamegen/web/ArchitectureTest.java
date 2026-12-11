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

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.module.ModuleDescriptor;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * webモジュールの依存関係の規約を検証する。
 */
class ArchitectureTest {

    private static final JavaClasses WEB = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("cherry.pnamegen.web");

    @Test
    void usesOnlyThePublicApiOfCore() {
        // coreのパッケージのうち、利用してよいものを列挙する(許可リスト)。coreに内部パッケージが追加されても検出できる
        noClasses().should().dependOnClassesThat(
                        resideInAPackage("cherry.pnamegen.core..")
                                .and(not(resideInAnyPackage("cherry.pnamegen.core", "cherry.pnamegen.core.dictionary"))))
                .because("coreの内部実装には依存せず、公開API(core、core.dictionary)のみを利用する")
                .check(WEB);
    }

    @Test
    void moduleDescriptorExportsNothingAndRequiresOnlyThePublicApiOfCore() throws IOException {
        ModuleDescriptor descriptor = ModuleDescriptors.of(PnamegenWebApplication.class);

        assertEquals("cherry.pnamegen.web", descriptor.name());
        assertTrue(descriptor.exports().isEmpty(), () -> "exports: " + descriptor.exports());
        assertTrue(descriptor.requires().stream().anyMatch(r -> r.name().equals("cherry.pnamegen.core")));
    }
}
