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
