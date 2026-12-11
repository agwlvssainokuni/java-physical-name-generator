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

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * webモジュールの依存関係の規約を検証する。
 */
class ArchitectureTest {

    private static final JavaClasses WEB = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("cherry.pnamegen.web");

    @Test
    void usesOnlyThePublicApiOfCore() {
        noClasses().should().dependOnClassesThat()
                .resideInAnyPackage("cherry.pnamegen.core.lookup..", "cherry.pnamegen.core.segment..",
                        "cherry.pnamegen.core.translate..", "cherry.pnamegen.core.format..",
                        "cherry.pnamegen.core.text..")
                .because("coreの内部実装には依存せず、公開API(core、core.dictionary)のみを利用する")
                .check(WEB);
    }
}
