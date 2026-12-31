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

import picocli.CommandLine;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * {@code -V}/{@code --version}とMCPのserverInfoで示すバージョンを提供する。バージョンはビルド時にリソースファイル
 * ({@code version.properties})へ埋め込まれたGradleのプロジェクトのバージョンを用いる。
 */
public class VersionProvider implements CommandLine.IVersionProvider {

    static final String RESOURCE = "version.properties";

    @Override
    public String[] getVersion() {
        return new String[] {"pnamegen-mcp " + version()};
    }

    /**
     * バージョン。リソースファイルがない、またはビルドで埋め込まれていない場合(IDEから直接実行した場合等)は
     * {@code (不明)}とする。
     */
    static String version() {
        try (InputStream in = VersionProvider.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                return "(不明)";
            }
            Properties properties = new Properties();
            properties.load(in);
            String version = properties.getProperty("version", "");
            return (version.isBlank() || version.contains("${")) ? "(不明)" : version;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
