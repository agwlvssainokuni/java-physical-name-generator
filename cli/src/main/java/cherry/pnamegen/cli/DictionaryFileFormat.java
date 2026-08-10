package cherry.pnamegen.cli;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;

/**
 * 辞書ファイルの形式(拡張子で判定)。
 */
public enum DictionaryFileFormat {
    PROPERTIES,
    CSV,
    TSV;

    /**
     * ファイルパスの拡張子から形式を判定する。
     */
    public static Optional<DictionaryFileFormat> fromPath(Path path) {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".properties")) {
            return Optional.of(PROPERTIES);
        }
        if (name.endsWith(".csv")) {
            return Optional.of(CSV);
        }
        if (name.endsWith(".tsv")) {
            return Optional.of(TSV);
        }
        return Optional.empty();
    }
}
