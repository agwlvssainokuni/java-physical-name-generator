package cherry.pnamegen.web;

import org.jspecify.annotations.Nullable;

/**
 * WEB UIフォームの入出力を保持するビューモデル。
 */
public class ConvertFormModel {

    private String inputText = "";
    private String caseToken = "camelCase";
    private String delimiter = "";
    private @Nullable String resultText;
    private @Nullable String errorMessage;

    public String getInputText() {
        return inputText;
    }

    public void setInputText(String inputText) {
        this.inputText = inputText;
    }

    public String getCaseToken() {
        return caseToken;
    }

    public void setCaseToken(String caseToken) {
        this.caseToken = caseToken;
    }

    public String getDelimiter() {
        return delimiter;
    }

    public void setDelimiter(String delimiter) {
        this.delimiter = delimiter;
    }

    public @Nullable String getResultText() {
        return resultText;
    }

    public void setResultText(@Nullable String resultText) {
        this.resultText = resultText;
    }

    public @Nullable String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(@Nullable String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
