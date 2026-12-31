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

package cherry.pnamegen.mcp;

import cherry.pnamegen.core.PhysicalNameConversionException;
import io.modelcontextprotocol.spec.McpSchema;

import java.util.Map;

/**
 * MCPのツール1つ。通信の形式とは切り離し、定義(名前・説明・入出力のスキーマ)と処理だけを持つ。
 */
interface PnamegenTool {

    /**
     * クライアントに示すツールの定義。
     */
    McpSchema.Tool definition();

    /**
     * ツールを実行する。
     *
     * @param arguments 引数({@link #definition()}の入力スキーマに適合することを検証済み)
     * @return 実行結果({@link #definition()}の出力スキーマに適合するJSONオブジェクト)
     * @throws PhysicalNameConversionException 想定内のエラーの場合(メッセージがクライアントに示される)
     */
    Map<String, Object> call(ToolArguments arguments);
}
