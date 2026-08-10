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

/**
 * 生成する物理名のケーススタイル。
 */
public enum CaseStyle {
    /** camelCase */
    LOWER_CAMEL_CASE,
    /** CamelCase(PascalCase) */
    UPPER_CAMEL_CASE,
    /** snake_case */
    SNAKE_CASE,
    /** SNAKE_CASE(全大文字) */
    SCREAMING_SNAKE_CASE,
    /** kebab-case */
    KEBAB_CASE,
    /** KEBAB-CASE(全大文字) */
    SCREAMING_KEBAB_CASE
}
