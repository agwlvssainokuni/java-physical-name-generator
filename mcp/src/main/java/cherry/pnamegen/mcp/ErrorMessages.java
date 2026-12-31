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

/**
 * 想定内のエラーを、利用者(AIエージェントを含む)向けのメッセージにする。
 */
class ErrorMessages {

    private ErrorMessages() {
    }

    /**
     * 例外を、原因を含めて1行のメッセージにする(例: {@code 辞書ファイル(CSV形式)の読み込みに失敗しました: a.csv
     * (原因: AccessDeniedException: a.csv)})。原因となるJDKの入出力例外はメッセージがファイルパスのみの場合があるため、
     * 例外の種類を添える。
     */
    static String describe(RuntimeException e) {
        Throwable cause = e.getCause();
        return cause == null ? String.valueOf(e.getMessage())
                : e.getMessage() + " (原因: " + cause.getClass().getSimpleName() + ": " + cause.getMessage() + ")";
    }
}
