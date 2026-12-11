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

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CaseStyleTokenValidatorTest {

    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();
    private static final Validator VALIDATOR = FACTORY.getValidator();

    @AfterAll
    static void closeFactory() {
        FACTORY.close();
    }

    private static Set<ConstraintViolation<ConvertRequest>> validate(String caseToken) {
        return VALIDATOR.validate(new ConvertRequest("顧客名", caseToken));
    }

    @ParameterizedTest
    @ValueSource(strings = {"camelCase", "CamelCase", "snake_case", "SNAKE_CASE", "kebab-case", "KEBAB-CASE"})
    void acceptsEveryCaseStyleToken(String token) {
        assertTrue(validate(token).isEmpty());
    }

    @Test
    void rejectsUnknownTokenWithListOfValidTokens() {
        Set<ConstraintViolation<ConvertRequest>> violations = validate("bogus");

        assertEquals(1, violations.size());
        assertEquals(CaseStyleTokenValidator.MESSAGE, violations.iterator().next().getMessage());
        assertTrue(CaseStyleTokenValidator.MESSAGE.contains("camelCase/CamelCase/snake_case/SNAKE_CASE/kebab-case/KEBAB-CASE"));
    }

    /** {@code @CaseStyleToken}のみを付けた項目(他の制約と切り分けてバリデータ単体を検証するため)。 */
    private record TokenOnly(@CaseStyleToken String token) {
    }

    private static Set<ConstraintViolation<TokenOnly>> validateTokenOnly(String token) {
        return VALIDATOR.validate(new TokenOnly(token));
    }

    @Test
    void acceptsNull() {
        // nullの扱い(必須かどうか)は@NotBlank等の他の制約に委ねる
        assertTrue(validateTokenOnly(null).isEmpty());
    }

    @Test
    void rejectsTokenDifferingOnlyInLetterCase() {
        Set<ConstraintViolation<TokenOnly>> violations = validateTokenOnly("camelcase");

        assertEquals(1, violations.size());
        assertEquals(CaseStyleTokenValidator.MESSAGE, violations.iterator().next().getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  "})
    void acceptsEmptyOrBlankTokenLeavingItToTheRequiredCheck(String token) {
        // 未入力は必須チェック(@NotBlank)に委ねるため、この制約では有効とする
        assertTrue(validateTokenOnly(token).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  "})
    void blankCaseOfRequestIsReportedOnlyAsRequired(String token) {
        Set<ConstraintViolation<ConvertRequest>> violations = validate(token);

        assertEquals(1, violations.size());
        assertEquals("必須項目です", violations.iterator().next().getMessage());
    }

    @Test
    void doesNotEvaluateUserInputAsMessageExpression() {
        // 入力値がメッセージテンプレートとして評価されないこと(式言語インジェクションの防止)
        Set<ConstraintViolation<ConvertRequest>> violations = validate("${1+1}");

        assertEquals(1, violations.size());
        String message = violations.iterator().next().getMessage();
        assertEquals(CaseStyleTokenValidator.MESSAGE, message);
        assertFalse(message.contains("${"));
    }
}
