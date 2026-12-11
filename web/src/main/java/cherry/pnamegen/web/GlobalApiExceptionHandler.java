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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Objects;

/**
 * JSON API(RestController群)のエラーレスポンスを{@link ErrorResponse}({@code {"error": "..."}})に統一する
 * (NFR-web-6, BR-web-9)。WEB UI(Thymeleaf、{@code @Controller}のみ)には適用されない
 * ({@code annotations}指定による範囲限定)。
 * <p>
 * ログ出力は、クライアント側の誤り(4xx)はdebugレベル、サーバ側の障害(5xx)はerrorレベル(スタックトレース付き)とする。
 */
@RestControllerAdvice(annotations = RestController.class)
public class GlobalApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalApiExceptionHandler.class);

    /** 入力検証エラー(必須項目の欠落、不正なケーススタイル等)。 */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        Class<?> requestType = e.getParameter().getParameterType();
        String message = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(fieldError -> jsonPropertyName(requestType, fieldError.getField()) + ": "
                        + fieldError.getDefaultMessage())
                .orElse("不正なリクエストです");
        log.debug("入力検証エラー", e);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(message));
    }

    private static boolean hasCause(Throwable e, Class<? extends Throwable> type) {
        for (Throwable cause = e; cause != null; cause = cause.getCause()) {
            if (type.isInstance(cause)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 項目名を、クライアントが送信したJSON上のキーに読み替える(例: {@code caseToken}→{@code case})。
     * {@code @JsonProperty}で名前が指定されていない項目や、入れ子の項目はそのまま返す。
     */
    static String jsonPropertyName(Class<?> type, String fieldName) {
        try {
            JsonProperty property = type.getDeclaredField(fieldName).getAnnotation(JsonProperty.class);
            return (property == null || property.value().isEmpty()) ? fieldName : property.value();
        } catch (NoSuchFieldException e) {
            return fieldName;
        }
    }

    /** リクエストボディがJSONとして解釈できない。 */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException e) {
        if (hasCause(e, RequestBodySizeLimitFilter.PayloadTooLargeException.class)) {
            // チャンク転送のリクエストボディが上限を超えた(RequestBodySizeLimitFilter参照)
            log.debug("リクエストボディが大きすぎます", e);
            return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE)
                    .body(new ErrorResponse(RequestBodySizeLimitFilter.MESSAGE));
        }
        log.debug("リクエストボディを解釈できません", e);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse("リクエストボディが不正です"));
    }

    /**
     * 辞書の読み込み失敗やトークナイザの初期化失敗等、サーバ側に起因するエラー。
     * 詳細(ファイルパス等)はログにのみ出力し、レスポンスには含めない。
     */
    @ExceptionHandler(PhysicalNameConversionException.class)
    public ResponseEntity<ErrorResponse> handleConversionError(PhysicalNameConversionException e) {
        log.error("変換エラー", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("変換処理中にエラーが発生しました"));
    }

    /**
     * 上記以外の例外。Springがステータスを定めている例外({@code ResponseStatusException}等)はそのステータスで、
     * それ以外の想定外の例外は500で応答する。想定外の例外の詳細はログにのみ出力し、レスポンスには含めない。
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleOther(Exception e) {
        if (hasCause(e, RequestBodySizeLimitFilter.PayloadTooLargeException.class)) {
            // リクエストボディを@RequestBody以外の方法で読んだ場合も、上限超過は413とする
            log.debug("リクエストボディが大きすぎます", e);
            return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE)
                    .body(new ErrorResponse(RequestBodySizeLimitFilter.MESSAGE));
        }
        if (e instanceof org.springframework.web.ErrorResponse springError) {
            HttpStatusCode status = springError.getStatusCode();
            String detail = springError.getBody().getDetail();
            log.debug("リクエストを処理できません(status={})", status.value(), e);
            return ResponseEntity.status(status).body(new ErrorResponse(
                    Objects.requireNonNullElse(detail, "リクエストを処理できません")));
        }
        log.error("想定外のエラー", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("内部エラーが発生しました"));
    }
}
