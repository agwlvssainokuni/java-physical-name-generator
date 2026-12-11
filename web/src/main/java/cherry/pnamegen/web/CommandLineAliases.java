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

import java.util.ArrayList;
import java.util.List;

/**
 * cliと共通の短いコマンドライン引数を、Spring Bootの設定プロパティの引数に読み替える。
 * <p>
 * {@code --dictionary=X}と{@code --dictionary X}を{@code --pnamegen.dictionary=X}に読み替える。
 * 複数回指定した場合、Spring Bootがカンマ区切りの1つの値にまとめる(先に指定したものほど優先)。
 * 読み替えた後もコマンドライン引数であるため、環境変数{@code PNAMEGEN_DICTIONARY}より優先される。
 */
class CommandLineAliases {

    /** cliと共通の辞書ファイルのオプション名。 */
    static final String DICTIONARY_OPTION = "--dictionary";

    /** 読み替え先の設定プロパティの引数(値の直前まで)。 */
    static final String DICTIONARY_PROPERTY_PREFIX = "--pnamegen.dictionary=";

    private CommandLineAliases() {
    }

    /**
     * コマンドライン引数を読み替える。読み替えの対象外の引数は、そのままの順序で返す。
     *
     * @throws IllegalArgumentException {@code --dictionary}が値を伴わずに末尾にある場合
     */
    static String[] apply(String[] args) {
        List<String> result = new ArrayList<>(args.length);
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (arg.startsWith(DICTIONARY_OPTION + "=")) {
                result.add(DICTIONARY_PROPERTY_PREFIX + arg.substring(DICTIONARY_OPTION.length() + 1));
            } else if (arg.equals(DICTIONARY_OPTION)) {
                if (i + 1 >= args.length) {
                    throw new IllegalArgumentException(DICTIONARY_OPTION + "に辞書ファイルを指定してください");
                }
                result.add(DICTIONARY_PROPERTY_PREFIX + args[++i]);
            } else {
                result.add(arg);
            }
        }
        return result.toArray(String[]::new);
    }
}
