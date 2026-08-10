package cherry.pnamegen.cli;

import cherry.pnamegen.core.CaseStyle;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * 解決済みのコマンドライン引数。
 *
 * @param inputFiles      入力ファイル群(0件の場合は標準入力から読み込む)
 * @param dictionaryFiles 辞書ファイル群(0件の場合あり)
 * @param outputFile      出力先ファイル(未指定なら標準出力に書き出す)
 * @param caseStyle       出力する物理名のケーススタイル(既定値解決済み)
 * @param delimiter       入出力の区切り文字(既定値解決済み)
 */
public record CliArguments(
        List<Path> inputFiles,
        List<Path> dictionaryFiles,
        Optional<Path> outputFile,
        CaseStyle caseStyle,
        String delimiter) {
}
