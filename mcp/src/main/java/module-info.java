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

module cherry.pnamegen.mcp {
    requires cherry.pnamegen.core;
    requires info.picocli;
    requires io.modelcontextprotocol.sdk.mcp.core;
    requires static org.jspecify;
    // MCP SDKのクラスに付いた注釈の解決のため、コンパイル時にのみ必要(SDKはモジュール宣言を持たず、必要なモジュールを示さない)
    requires static com.fasterxml.jackson.annotation;

    // picocliがオプションのフィールドへリフレクションで値を設定するため
    opens cherry.pnamegen.mcp to info.picocli;
}
