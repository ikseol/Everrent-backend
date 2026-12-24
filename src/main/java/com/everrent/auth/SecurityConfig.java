package com.everrent.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class SecurityConfig {
    @Bean PasswordEncoder passwords() { return new BCryptPasswordEncoder(12); }

    @Bean UserDetailsService accounts(AuthRepository repo) {
        return email -> {
            var user = repo.find(AuthService.normalize(email), false)
                .filter(a -> a.hash() != null && a.active())
                .orElseThrow(() -> new UsernameNotFoundException("로그인 실패"));
            return User.withUsername(user.email()).password(user.hash()).roles(user.role()).build();
        };
    }

    @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/health", "/api/auth/csrf", "/api/auth/register",
                "/api/auth/verify", "/api/auth/resend", "/api/auth/login").permitAll()
            .requestMatchers("/api/users/me").authenticated()

            // 아랫줄은 카테고리와 물품 API를 테스트하기 위해서 임시로 추가했습니다. 추가하지 않으면 테스트 불가능.
            .requestMatchers(
                    "/api/categories", // 카테고리 전체
                    "/api/categories/**", // 카테고리 단건
                    "/api/items",  // 물품 전체
                    "/api/items/{itemId}/images", // 물품 이미지 업로드
                    "/api/items/**", // 물품상세 + 이미지 조회
                    "/files/**" // 이미지 불러오기
            ).authenticated()
            // 예외(404/400/500 등)가 denyAll에 막혀 403으로 바뀌는 것을 방지하기 위해 허용 (테스트용)
            .requestMatchers("/error").permitAll()

            .anyRequest().denyAll())
            .exceptionHandling(e -> e.authenticationEntryPoint((req,res,ex) -> res.setStatus(401)))
            .formLogin(f -> f.loginPage("/login").loginProcessingUrl("/api/auth/login")
                .usernameParameter("email")
                .successHandler((req,res,a) -> res.setStatus(204))
                .failureHandler((req,res,ex) -> res.setStatus(401)))
            .logout(l -> l.logoutUrl("/api/auth/logout")
                .logoutSuccessHandler((req,res,a) -> res.setStatus(204)))
            .build();
    }
}
