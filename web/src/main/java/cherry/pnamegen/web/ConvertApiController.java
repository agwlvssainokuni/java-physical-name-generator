package cherry.pnamegen.web;

import cherry.pnamegen.core.CaseStyle;
import cherry.pnamegen.core.CaseStyleTokens;
import cherry.pnamegen.core.PhysicalNameConverter;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * JSON API({@code POST /api/convert})を提供する(BR-web-8, BR-web-9)。
 */
@RestController
public class ConvertApiController {

    private final PhysicalNameConverter converter;

    public ConvertApiController(PhysicalNameConverter converter) {
        this.converter = converter;
    }

    @PostMapping("/api/convert")
    public ConvertResponse convert(@Valid @RequestBody ConvertRequest request) {
        CaseStyle style = CaseStyleTokens.resolve(request.caseToken())
                .orElseThrow(() -> new IllegalArgumentException("不正なcase値です: " + request.caseToken()));
        String output = converter.convert(request.input(), style);
        return new ConvertResponse(request.input(), output);
    }
}
