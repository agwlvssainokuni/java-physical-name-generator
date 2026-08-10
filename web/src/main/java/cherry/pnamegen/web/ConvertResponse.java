package cherry.pnamegen.web;

/**
 * JSON APIのレスポンスボディ(成功時)。
 *
 * @param input  変換対象の論理名(エコーバック)
 * @param output 指定ケースでの物理名
 */
public record ConvertResponse(String input, String output) {
}
