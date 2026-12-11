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

package cherry.pnamegen.core.dictionary;

import cherry.pnamegen.core.PhysicalNameConversionException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CoderResult;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * 辞書ファイルから辞書エントリ群を読み込む{@link DictionarySource}実装。
 * ファイルは{@link #load()}の呼び出しごとに読み直すため、リロード時にはファイルの最新の内容が反映される。
 * <p>
 * 文字コードはUTF-8とする。先頭のBOM(U+FEFF)は読み飛ばす。UTF-8として不正なバイト列を含む場合
 * (Shift_JIS等の別の文字コードで保存されたファイル等)は、置換文字に置き換えて読み込むことはせず、
 * 該当箇所の行番号を示してエラーとする。
 */
public class FileDictionarySource implements DictionarySource {

    private final Path path;
    private final DictionaryFormat format;

    public FileDictionarySource(Path path, DictionaryFormat format) {
        this.path = path;
        this.format = format;
    }

    /**
     * ファイルパスの拡張子({@code .properties}/{@code .csv}/{@code .tsv})から形式を判定して生成する。
     *
     * @throws PhysicalNameConversionException 拡張子がサポート対象外の場合
     */
    public static FileDictionarySource of(Path path) {
        DictionaryFormat format = DictionaryFormat.fromPath(path)
                .orElseThrow(() -> new PhysicalNameConversionException(
                        "サポートされない辞書ファイル形式です(.properties/.csv/.tsvのみ対応): " + path));
        return new FileDictionarySource(path, format);
    }

    /**
     * 辞書ファイルの形式。
     */
    public DictionaryFormat format() {
        return format;
    }

    /**
     * @throws PhysicalNameConversionException ファイルの読み込みに失敗した場合、またはUTF-8として不正なバイト列を含む場合
     */
    @Override
    public List<DictionaryEntry> load() {
        String content;
        try {
            content = decodeUtf8(Files.readAllBytes(path));
        } catch (MalformedContentException e) {
            // 原因はメッセージで完結して伝わるため、例外の連鎖は付けない
            throw new PhysicalNameConversionException(
                    "辞書ファイル(" + format.displayName() + ")にUTF-8として解釈できないバイト列があります("
                            + e.lineNumber() + "行目)。文字コードをUTF-8にしてください: " + path);
        } catch (IOException e) {
            throw new PhysicalNameConversionException(
                    "辞書ファイル(" + format.displayName() + ")の読み込みに失敗しました: " + path, e);
        }
        try (BufferedReader reader = new BufferedReader(new StringReader(stripBom(content)))) {
            return format.parse(reader);
        } catch (IOException e) {
            // 文字列からの読み込みであり発生しない
            throw new IllegalStateException(e);
        }
    }

    /**
     * バイト列をUTF-8として厳密に(不正なバイト列を置換せずに)復号する。
     *
     * @throws MalformedContentException UTF-8として不正なバイト列を含む場合
     */
    static String decodeUtf8(byte[] bytes) throws MalformedContentException {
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
            throw new MalformedContentException(lineNumberAt(bytes, in.position()));
        }
        return out.flip().toString();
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

    private static String stripBom(String content) {
        return content.startsWith("\uFEFF") ? content.substring(1) : content;
    }

    /**
     * 辞書ファイルの内容がUTF-8として不正なバイト列を含むことを表す。
     */
    static class MalformedContentException extends IOException {

        private final int lineNumber;

        MalformedContentException(int lineNumber) {
            super("UTF-8として不正なバイト列があります(" + lineNumber + "行目)");
            this.lineNumber = lineNumber;
        }

        int lineNumber() {
            return lineNumber;
        }
    }
}
