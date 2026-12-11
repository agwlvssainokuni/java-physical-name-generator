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

import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * リクエストボディの大きさを制限するフィルタ。JSON API({@code /api/**})に適用する。
 * <p>
 * Tomcatのリクエストボディの上限はフォーム送信にしか作用せず、JSONのリクエストボディは上限なく読み込まれるため、
 * 巨大なリクエストによるメモリの枯渇を防ぐ目的で設ける。
 * <ul>
 * <li>{@code Content-Length}が上限を超える場合は、ボディを読まずに{@code 413 Payload Too Large}で応答する。</li>
 * <li>{@code Content-Length}がない場合(チャンク転送)は、読み込みながらバイト数を数え、上限を超えた時点で
 * {@link PayloadTooLargeException}を送出する({@link GlobalApiExceptionHandler}が413に変換する)。</li>
 * </ul>
 */
public class RequestBodySizeLimitFilter extends OncePerRequestFilter {

    /** リクエストボディの上限(バイト)。 */
    static final long MAX_BODY_BYTES = 64 * 1024;

    static final String MESSAGE = "リクエストボディが大きすぎます(上限: " + MAX_BODY_BYTES / 1024 + "KB)";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long contentLength = request.getContentLengthLong();
        if (contentLength > MAX_BODY_BYTES) {
            response.setStatus(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8);
            // MESSAGEは固定の文字列であり、JSONとしてのエスケープは不要
            response.getWriter().write("{\"error\":\"" + MESSAGE + "\"}");
            return;
        }
        chain.doFilter(contentLength >= 0 ? request : new SizeLimitedRequest(request), response);
    }

    /**
     * リクエストボディが上限を超えたことを表す。
     */
    static class PayloadTooLargeException extends IOException {
        PayloadTooLargeException() {
            super(MESSAGE);
        }
    }

    /**
     * 読み込んだバイト数を数え、上限を超えた時点で{@link PayloadTooLargeException}を送出するリクエスト。
     */
    private static class SizeLimitedRequest extends HttpServletRequestWrapper {

        private final ServletInputStream inputStream;

        SizeLimitedRequest(HttpServletRequest request) throws IOException {
            super(request);
            this.inputStream = new SizeLimitedInputStream(request.getInputStream());
        }

        @Override
        public ServletInputStream getInputStream() {
            return inputStream;
        }

        @Override
        public BufferedReader getReader() {
            String encoding = getCharacterEncoding();
            Charset charset = (encoding != null) ? Charset.forName(encoding) : StandardCharsets.UTF_8;
            return new BufferedReader(new InputStreamReader(inputStream, charset));
        }
    }

    private static class SizeLimitedInputStream extends ServletInputStream {

        private final ServletInputStream delegate;
        private long count = 0;

        SizeLimitedInputStream(ServletInputStream delegate) {
            this.delegate = delegate;
        }

        @Override
        public int read() throws IOException {
            int b = delegate.read();
            if (b >= 0) {
                addAndCheck(1);
            }
            return b;
        }

        @Override
        public int read(byte[] buffer, int offset, int length) throws IOException {
            int n = delegate.read(buffer, offset, length);
            if (n > 0) {
                addAndCheck(n);
            }
            return n;
        }

        private void addAndCheck(int n) throws PayloadTooLargeException {
            count += n;
            if (count > MAX_BODY_BYTES) {
                throw new PayloadTooLargeException();
            }
        }

        @Override
        public boolean isFinished() {
            return delegate.isFinished();
        }

        @Override
        public boolean isReady() {
            return delegate.isReady();
        }

        @Override
        public void setReadListener(ReadListener readListener) {
            delegate.setReadListener(readListener);
        }
    }
}
