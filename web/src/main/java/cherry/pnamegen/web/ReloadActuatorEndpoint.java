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

import cherry.pnamegen.core.PhysicalNameConverter;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.WriteOperation;
import org.springframework.stereotype.Component;

/**
 * 辞書リロード用のActuatorカスタムエンドポイント({@code POST /actuator/reload})。
 * 成功時は{@code 204 No Content}を返す。リロードは呼び出し時にのみ実行され、ファイル変更の自動検知は行わない。
 * HTTPでの公開には{@code management.endpoints.web.exposure.include}に{@code reload}を含める必要がある
 * (application.ymlで設定済み)。
 */
@Component
@Endpoint(id = "reload")
public class ReloadActuatorEndpoint {

    private final PhysicalNameConverter converter;

    public ReloadActuatorEndpoint(PhysicalNameConverter converter) {
        this.converter = converter;
    }

    @WriteOperation
    public void reload() {
        converter.reload();
    }
}
