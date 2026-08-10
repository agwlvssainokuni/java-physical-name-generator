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
