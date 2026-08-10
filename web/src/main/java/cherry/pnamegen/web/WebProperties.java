package cherry.pnamegen.web;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * {@code pnamegen.web}配下の設定プロパティ。
 *
 * @param dictionaryFiles 起動時に読み込む辞書ファイルのパス一覧(未設定の場合は空リスト)
 */
@ConfigurationProperties(prefix = "pnamegen.web")
public record WebProperties(List<String> dictionaryFiles) {

    public WebProperties {
        dictionaryFiles = dictionaryFiles == null ? List.of() : dictionaryFiles;
    }
}
