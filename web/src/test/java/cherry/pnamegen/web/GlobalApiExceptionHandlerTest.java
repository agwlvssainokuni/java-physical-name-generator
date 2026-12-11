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
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class GlobalApiExceptionHandlerTest {

    private final GlobalApiExceptionHandler handler = new GlobalApiExceptionHandler();

    @Test
    void conversionErrorIsReportedAsServerErrorWithoutInternalDetails() {
        PhysicalNameConversionException e = new PhysicalNameConversionException(
                "辞書ファイル(CSV形式)の読み込みに失敗しました: /secret/dict.csv", new IOException("boom"));

        ResponseEntity<ErrorResponse> response = handler.handleConversionError(e);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse(response.getBody().error().contains("/secret/dict.csv"));
    }

    @Test
    void unexpectedExceptionIsReportedAsServerErrorWithoutInternalDetails() {
        ResponseEntity<ErrorResponse> response = handler.handleOther(new IllegalStateException("secret detail"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("内部エラーが発生しました", response.getBody().error());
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

    @Test
    void jsonPropertyNameFallsBackToFieldName() {
        assertEquals("input", GlobalApiExceptionHandler.jsonPropertyName(ConvertRequest.class, "input"));
        assertEquals("nested.path", GlobalApiExceptionHandler.jsonPropertyName(ConvertRequest.class, "nested.path"));
    }
}
