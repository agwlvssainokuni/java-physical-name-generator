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
