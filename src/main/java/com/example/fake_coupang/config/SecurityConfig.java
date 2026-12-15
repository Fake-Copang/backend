package com.example.fake_coupang.config;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public CsrfTokenRepository csrfTokenRepository() {
        return new HttpSessionCsrfTokenRepository();
    }

    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http,
            SecurityContextRepository contextRepository,
            CsrfTokenRepository csrfRepository
    ) throws Exception {

        http
                .cors(cors -> cors.configurationSource(
                        corsConfigurationSource()
                ))

                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfRepository)
                )

                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)

                .securityContext(context -> context
                        .securityContextRepository(contextRepository)
                        .requireExplicitSave(true)
                )

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.IF_REQUIRED
                        )
                )

                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint(
                                (request, response, e) -> {

                                    response.setStatus(401);
                                    response.setContentType(
                                            "application/json;charset=UTF-8"
                                    );

                                    response.getWriter().write("""
                                            {
                                                "code": "UNAUTHORIZED",
                                                "message": "로그인이 필요합니다."
                                            }
                                            """);
                                }
                        )

                        .accessDeniedHandler(
                                (request, response, e) -> {

                                    Authentication authentication =
                                            SecurityContextHolder
                                                    .getContext()
                                                    .getAuthentication();

                                    boolean unauthenticated =
                                            authentication == null
                                                    || !authentication.isAuthenticated()
                                                    || authentication instanceof AnonymousAuthenticationToken;

                                    // 상품 추가 요청에서 미로그인 상태는 401 반환
                                    boolean devProductRequest =
                                            "POST".equals(request.getMethod())
                                                    && request.getRequestURI().equals(
                                                    request.getContextPath()
                                                            + "/api/dev/products"
                                            );

                                    if (devProductRequest
                                            && unauthenticated) {

                                        response.setStatus(401);
                                        response.setContentType(
                                                "application/json;charset=UTF-8"
                                        );

                                        response.getWriter().write("""
                                                {
                                                    "code": "UNAUTHORIZED",
                                                    "message": "로그인이 필요합니다."
                                                }
                                                """);

                                        return;
                                    }

                                    response.setStatus(403);
                                    response.setContentType(
                                            "application/json;charset=UTF-8"
                                    );

                                    response.getWriter().write("""
                                            {
                                                "code": "FORBIDDEN",
                                                "message": "접근 권한이 없거나 잘못된 요청입니다."
                                            }
                                            """);
                                }
                        )

                )

                .authorizeHttpRequests(auth -> auth

                        // Spring Boot 내부 오류 처리 허용
                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        // CORS 사전 요청 허용
                        .requestMatchers(
                                HttpMethod.OPTIONS, "/**"
                        ).permitAll()

                        // 비로그인 접근 가능 인증 API
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/login",
                                "/api/auth/signup",
                                "/api/auth/logout"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/auth/check-email",
                                "/api/auth/csrf"
                        ).permitAll()

                        // 상품 조회 허용
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/products",
                                "/api/products/**"
                        ).permitAll()

                        // 개발자 상품 추가 API
                        // 개발자 권한 자체는 Controller에서 검사
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/dev/products"
                        ).authenticated()

                        // 일반 사용자의 배송 상태 조작 방지
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/orders/*/status"
                        ).denyAll()

                        // 기존 상품 수정 API 차단 유지
                        .requestMatchers(
                                "/api/products",
                                "/api/products/**"
                        ).denyAll()

                        // 로그인 필수 API
                        .requestMatchers(
                                "/api/auth/me",
                                "/api/orders",
                                "/api/orders/**",
                                "/api/room",
                                "/api/room/**",
                                "/api/wallet",
                                "/api/wallet/**"
                        ).authenticated()

                        // 등록되지 않은 요청 차단
                        .anyRequest().denyAll()
                );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOriginPatterns(List.of(
                "http://localhost:[*]",
                "http://127.0.0.1:[*]",
                "https://frontend-phi-lac-81.vercel.app"
        ));

        config.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
        ));

        config.setAllowedHeaders(List.of("*"));

        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }
}