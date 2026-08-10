package cherry.pnamegen.web;

import cherry.pnamegen.core.PhysicalNameConverter;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 辞書リロードの実運用手段({@code POST /admin/reload}、BR-web-4)。無認証(NFR Requirements Q4)。
 */
@RestController
public class AdminReloadController {

    private final PhysicalNameConverter converter;

    public AdminReloadController(PhysicalNameConverter converter) {
        this.converter = converter;
    }

    @PostMapping("/admin/reload")
    public void reload() {
        converter.reload();
    }
}
