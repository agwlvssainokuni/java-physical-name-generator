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

import cherry.pnamegen.core.PhysicalNameConversionException;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class GlobalApiExceptionHandlerTest {

    private final GlobalApiExceptionHandler handler = new GlobalApiExceptionHandler();

    @Test
    void conversionErrorIsReportedAsServerErrorWithoutInternalDetails() {
        PhysicalNameConversionException e = new PhysicalNameConversionException(
                "辞書ファイル(CSV形式)の読み込みに失敗しました: /secret/dict.csv", new IOException("boom"));

        ResponseEntity<ErrorResponse> response = handler.handleConversionError(e);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse(response.getBody().error().contains("/secret/dict.csv"));
        assertEquals("変換処理中にエラーが発生しました", response.getBody().error());
    }

    @Test
    void validationErrorWithoutFieldErrorsIsReportedAsBadRequest() throws Exception {
        // 項目に紐づかない(オブジェクト全体の)エラーのみの場合は、項目名を示さない固定の文言とする
        MethodParameter parameter = new MethodParameter(
                ConvertApiController.class.getMethod("convert", ConvertRequest.class), 0);
        ConvertRequest request = new ConvertRequest("顧客名", "camelCase");
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(request, "convertRequest");
        bindingResult.addError(new ObjectError("convertRequest", "オブジェクト全体のエラー"));

        ResponseEntity<ErrorResponse> response = handler.handleValidation(
                new MethodArgumentNotValidException(parameter, bindingResult));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("不正なリクエストです", response.getBody().error());
    }

    @Test
    void exceptionWithSpringDefinedStatusButNoDetailUsesDefaultMessage() {
        ResponseStatusException e = new ResponseStatusException(HttpStatus.CONFLICT);
        assertNull(e.getBody().getDetail());

        ResponseEntity<ErrorResponse> response = handler.handleOther(e);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("リクエストを処理できません", response.getBody().error());
    }

    @Test
    void unexpectedExceptionIsReportedAsServerErrorWithoutInternalDetails() {
        ResponseEntity<ErrorResponse> response = handler.handleOther(new IllegalStateException("secret detail"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("内部エラーが発生しました", response.getBody().error());
    }

    @Test
    void payloadTooLargeIsReportedAs413EvenWhenWrappedInAnUnexpectedException() {
        ResponseEntity<ErrorResponse> response = handler.handleOther(
                new IllegalStateException(new RequestBodySizeLimitFilter.PayloadTooLargeException()));

        assertEquals(HttpStatus.CONTENT_TOO_LARGE, response.getStatusCode());
        assertEquals(RequestBodySizeLimitFilter.MESSAGE, response.getBody().error());
    }

    @Test
    void exceptionWithSpringDefinedStatusKeepsThatStatus() {
        ResponseEntity<ErrorResponse> response = handler.handleOther(
                new ResponseStatusException(HttpStatus.CONFLICT, "競合しています"));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("競合しています", response.getBody().error());
    }

    @Test
    void jsonPropertyNameUsesJsonPropertyAnnotation() {
        assertEquals("case", GlobalApiExceptionHandler.jsonPropertyName(ConvertRequest.class, "caseToken"));
    }

    /** {@code @JsonProperty}で名前を指定していない項目を持つ型。 */
    private record EmptyJsonPropertyValue(@JsonProperty String value) {
    }

    @Test
    void jsonPropertyNameFallsBackToFieldNameWhenJsonPropertyValueIsEmpty() {
        assertEquals("value", GlobalApiExceptionHandler.jsonPropertyName(EmptyJsonPropertyValue.class, "value"));
    }

    @Test
    void jsonPropertyNameFallsBackToFieldName() {
        assertEquals("input", GlobalApiExceptionHandler.jsonPropertyName(ConvertRequest.class, "input"));
        assertEquals("nested.path", GlobalApiExceptionHandler.jsonPropertyName(ConvertRequest.class, "nested.path"));
    }
}
