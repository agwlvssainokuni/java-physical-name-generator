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

package cherry.pnamegen.cli;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CoderResult;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;

/**
 * 入力をUTF-8として厳密に(不正なバイト列を置換文字に置き換えずに)復号する。先頭のBOM(U+FEFF)は除去する。
 * 不正なバイト列を含む場合は、入力元と行番号を示して{@link InvalidInputException}を送出する。
 */
class StrictUtf8 {

    private StrictUtf8() {
    }

    /**
     * バイト列をUTF-8として厳密に復号する。
     *
     * @param bytes       入力のバイト列
     * @param sourceLabel エラーメッセージに用いる入力元(例: {@code 入力ファイル(in.txt)}、{@code 標準入力})
     * @return 復号した文字列(先頭のBOMは除去済み)
     * @throws InvalidInputException UTF-8として不正なバイト列を含む場合
     */
    static String decode(byte[] bytes, String sourceLabel) throws InvalidInputException {
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);
        ByteBuffer in = ByteBuffer.wrap(bytes);
        // UTF-8は1バイトあたり最大1文字(char)に復号されるため、バイト数分の容量で足りる
        CharBuffer out = CharBuffer.allocate(bytes.length);
        CoderResult result = decoder.decode(in, out, true);
        if (!result.isError()) {
            result = decoder.flush(out);
        }
        if (result.isError()) {
            throw new InvalidInputException(sourceLabel + "にUTF-8として解釈できないバイト列があります("
                    + lineNumberAt(bytes, in.position()) + "行目)。文字コードをUTF-8にしてください");
        }
        String text = out.flip().toString();
        return text.startsWith("﻿") ? text.substring(1) : text;
    }

    /** バイト位置{@code offset}が属する行の行番号(1始まり)。改行(LF)のバイトは複数バイト文字の一部に現れない。 */
    private static int lineNumberAt(byte[] bytes, int offset) {
        int line = 1;
        for (int i = 0; i < offset; i++) {
            if (bytes[i] == '\n') {
                line++;
            }
        }
        return line;
    }
}
