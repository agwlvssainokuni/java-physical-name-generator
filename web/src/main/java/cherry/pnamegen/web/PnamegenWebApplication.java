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

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

/**
 * webのエントリポイント。
 * <p>
 * 認証は行わない(Spring SecurityはHTTPセキュリティヘッダの付与のみに用いる、{@link SecurityConfig}参照)ため、
 * 利用者情報の自動構成({@link UserDetailsServiceAutoConfiguration})を除外する。除外しない場合、使われない
 * パスワードが自動生成され、起動時に警告が出力される。
 * <p>
 * コマンドライン引数のうち、cliと共通の{@code --dictionary}は{@link CommandLineAliases}で設定プロパティに読み替える。
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class PnamegenWebApplication {

    public static void main(String[] args) {
        String[] resolvedArgs;
        try {
            resolvedArgs = CommandLineAliases.apply(args);
        } catch (IllegalArgumentException e) {
            // 引数の誤りは、cliと同様にスタックトレースを出さず1行で報告する
            System.err.println("エラー: " + e.getMessage());
            System.exit(1);
            return;
        }
        SpringApplication.run(PnamegenWebApplication.class, resolvedArgs);
    }
}
