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

import java.util.List;
import java.util.Map;

/**
 * ツールの引数。値の型は、入力スキーマによる検証(MCP SDKが行う)を通ったものであることを前提とする。
 *
 * @param values 引数名と値
 */
record ToolArguments(Map<String, Object> values) {

    /** 必須の文字列の配列。 */
    List<String> strings(String name) {
        return ((List<?>) values.getOrDefault(name, List.of())).stream().map(String.class::cast).toList();
    }

    /** 省略可能な文字列。 */
    String string(String name, String defaultValue) {
        return (String) values.getOrDefault(name, defaultValue);
    }

    /** 省略可能な整数。 */
    int integer(String name, int defaultValue) {
        return ((Number) values.getOrDefault(name, defaultValue)).intValue();
    }

    /** 省略可能な真偽値。 */
    boolean bool(String name, boolean defaultValue) {
        return (Boolean) values.getOrDefault(name, defaultValue);
    }
}
