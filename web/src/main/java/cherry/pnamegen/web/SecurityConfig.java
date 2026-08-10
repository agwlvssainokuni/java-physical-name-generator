package cherry.pnamegen.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

/**
 * 認証は行わず({@code permitAll}、要件定義書NFR3.1)、HTTPセキュリティヘッダの付与のみを目的とした
 * Spring Security設定(SECURITY-04、NFR設計セキュリティパターン参照)。
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                // JSON API・管理系エンドポイントはブラウザセッションを前提としないため、
                // CSRF保護の対象から除外する(WEB UIのフォーム送信はCSRF保護の対象のまま)。
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**", "/admin/**", "/actuator/**"))
                .headers(headers -> headers
                        .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'self'"))
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .maxAgeInSeconds(31536000))
                        .frameOptions(frame -> frame.deny())
                        .referrerPolicy(referrer -> referrer
                                .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)));
        return http.build();
    }
}
