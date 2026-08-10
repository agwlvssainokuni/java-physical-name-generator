package cherry.pnamegen.web;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

/**
 * JSON APIのリクエストボディ({@code POST /api/convert})。
 *
 * @param input     変換対象の論理名
 * @param caseToken ケーススタイルのトークン(JSON上のキーは{@code case})
 */
public record ConvertRequest(
        @NotBlank(message = "input is required") String input,
        @JsonProperty("case") @NotBlank(message = "case is required") String caseToken) {
}
