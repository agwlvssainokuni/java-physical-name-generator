package cherry.pnamegen.core.dictionary;

import cherry.pnamegen.core.PhysicalNameConversionException;

import java.nio.file.Path;
import java.util.Locale;

/**
 * ファイルパスの拡張子から適切な{@link DictionarySource}実装を生成するファクトリ。
 */
public class DictionarySources {

    private DictionarySources() {
    }

    /**
     * ファイルパスの拡張子(`.properties`/`.csv`/`.tsv`)から{@link DictionarySource}を生成する。
     *
     * @throws PhysicalNameConversionException 拡張子がサポート対象外の場合
     */
    public static DictionarySource fromPath(Path path) {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".properties")) {
            return new PropertiesDictionarySource(path);
        }
        if (name.endsWith(".csv")) {
            return new CsvDictionarySource(path);
        }
        if (name.endsWith(".tsv")) {
            return new TsvDictionarySource(path);
        }
        throw new PhysicalNameConversionException(
                "サポートされない辞書ファイル形式です(.properties/.csv/.tsvのみ対応): " + path);
    }
}
