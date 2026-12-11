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

package cherry.pnamegen.cli;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * cliモジュールの依存関係の規約を検証する。
 */
class ArchitectureTest {

    private static final JavaClasses CLI = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("cherry.pnamegen.cli");

    @Test
    void usesOnlyThePublicApiOfCore() {
        classes().should().onlyDependOnClassesThat()
                .resideInAnyPackage("cherry.pnamegen.cli..", "cherry.pnamegen.core", "cherry.pnamegen.core.dictionary",
                        "java..", "org.jspecify..", "org.slf4j..", "picocli..")
                .because("coreの内部実装には依存せず、公開API(core、core.dictionary)のみを利用する")
                .check(CLI);
    }

    @Test
    void doesNotDependOnSpring() {
        noClasses().should().dependOnClassesThat().resideInAPackage("org.springframework..")
                .because("cliは起動の速さと依存の少なさのため、Springを使わずpicocliのみで動作させる")
                .check(CLI);
    }
}
