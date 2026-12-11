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
import cherry.pnamegen.core.PhysicalNameConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.WriteOperation;
import org.springframework.boot.actuate.endpoint.web.WebEndpointResponse;
import org.springframework.stereotype.Component;

/**
 * 辞書リロード用のActuatorカスタムエンドポイント({@code POST /actuator/reload})。
 * 成功時は{@code 204 No Content}を返す。失敗時(辞書ファイルの読み込み失敗等)は{@code 500}と
 * {@link ErrorResponse}({@code {"error": "..."}})を返し、以前の辞書を引き続き使用する(詳細はログにのみ出力する)。
 * リロードは呼び出し時にのみ実行され、ファイル変更の自動検知は行わない。
 * HTTPでの公開には{@code management.endpoints.web.exposure.include}に{@code reload}を含める必要がある
 * (application.ymlで設定済み)。
 */
@Component
@Endpoint(id = "reload")
public class ReloadActuatorEndpoint {

    private static final Logger log = LoggerFactory.getLogger(ReloadActuatorEndpoint.class);

    static final String FAILURE_MESSAGE = "辞書の再読み込みに失敗しました。以前の辞書を引き続き使用します";

    private final PhysicalNameConverter converter;

    public ReloadActuatorEndpoint(PhysicalNameConverter converter) {
        this.converter = converter;
    }

    @WriteOperation
    public WebEndpointResponse<ErrorResponse> reload() {
        try {
            converter.reload();
            return new WebEndpointResponse<>(WebEndpointResponse.STATUS_NO_CONTENT);
        } catch (PhysicalNameConversionException e) {
            log.error("辞書の再読み込みに失敗しました", e);
            return new WebEndpointResponse<>(new ErrorResponse(FAILURE_MESSAGE),
                    WebEndpointResponse.STATUS_INTERNAL_SERVER_ERROR);
        }
    }
}
