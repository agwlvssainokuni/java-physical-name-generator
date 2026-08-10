package cherry.pnamegen.core;

/**
 * core内で発生する変換関連エラーを表す非チェック例外。
 */
public class PhysicalNameConversionException extends RuntimeException {

    public PhysicalNameConversionException(String message) {
        super(message);
    }

    public PhysicalNameConversionException(String message, Throwable cause) {
        super(message, cause);
    }
}
