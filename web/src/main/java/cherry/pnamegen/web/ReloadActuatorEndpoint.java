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
 * Spring Boot Actuatorのカスタムエンドポイントとしての実装方法を確認するための参考実装
 * (NFR Requirements Q3)。実運用では{@link AdminReloadController}({@code POST /admin/reload})を使用する。
 * 有効化するには{@code management.endpoints.web.exposure.include: reload}の設定が必要。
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
