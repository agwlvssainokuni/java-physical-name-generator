package cherry.pnamegen.web;

/**
 * JSON APIのレスポンスボディ(失敗時、BR-web-9)。
 *
 * @param error エラーメッセージ
 */
public record ErrorResponse(String error) {
}
