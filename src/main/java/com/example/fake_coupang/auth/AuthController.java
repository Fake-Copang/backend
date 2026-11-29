package com.example.fake_coupang.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final SecurityContextRepository contextRepository;
    private final CsrfTokenRepository csrfTokenRepository;

    public AuthController(
            AuthService authService,
            SecurityContextRepository contextRepository,
            CsrfTokenRepository csrfTokenRepository
    ) {
        this.authService = authService;
        this.contextRepository = contextRepository;
        this.csrfTokenRepository = csrfTokenRepository;
    }

    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<AuthDto.UserResponse> login(
            @RequestBody AuthDto.LoginRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse
    ) {
        AuthDto.UserResponse user = authService.login(request);

        // 세션 생성 및 기존 세션 ID 변경
        servletRequest.getSession(true);
        servletRequest.changeSessionId();

        // 인증 정보 생성
        UsernamePasswordAuthenticationToken authentication =
                UsernamePasswordAuthenticationToken.authenticated(
                        user.id(),
                        null,
                        List.of(
                                new SimpleGrantedAuthority("ROLE_USER")
                        )
                );

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);

        // 인증 정보를 세션에 저장
        contextRepository.saveContext(
                context,
                servletRequest,
                servletResponse
        );

        // 로그인 이후 CSRF 토큰 갱신
        csrfTokenRepository.saveToken(
                null,
                servletRequest,
                servletResponse
        );

        return ResponseEntity.ok(user);
    }

    // GET /api/auth/check-email?email=
    @GetMapping("/check-email")
    public ResponseEntity<AuthDto.EmailCheckResponse> checkEmail(
            @RequestParam(required = false) String email
    ) {
        return ResponseEntity.ok(
                authService.checkEmail(email)
        );
    }

    // POST /api/auth/signup
    @PostMapping("/signup")
    public ResponseEntity<AuthDto.UserResponse> signup(
            @RequestBody AuthDto.SignupRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.signup(request));
    }

    // GET /api/auth/me
    @GetMapping("/me")
    public ResponseEntity<AuthDto.UserResponse> getMe(
            @AuthenticationPrincipal Long userId
    ) {
        return ResponseEntity.ok(
                authService.getMe(userId)
        );
    }

    // POST /api/auth/logout
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            HttpServletRequest request
    ) {
        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        SecurityContextHolder.clearContext();

        return ResponseEntity.noContent().build();
    }

    // GET /api/auth/csrf
    @GetMapping("/csrf")
    public ResponseEntity<AuthDto.CsrfResponse> csrf(
            CsrfToken token
    ) {
        return ResponseEntity.ok(
                new AuthDto.CsrfResponse(
                        token.getHeaderName(),
                        token.getToken()
                )
        );
    }

    @ExceptionHandler(AuthException.class)
    public ResponseEntity<AuthDto.ErrorResponse> handleAuthError(
            AuthException e
    ) {
        return ResponseEntity
                .status(e.getStatus())
                .body(new AuthDto.ErrorResponse(
                        e.getCode(),
                        e.getMessage()
                ));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<AuthDto.ErrorResponse> handleInvalidBody(
            HttpMessageNotReadableException e
    ) {
        return ResponseEntity
                .badRequest()
                .body(new AuthDto.ErrorResponse(
                        "INVALID_INPUT",
                        "잘못된 요청 형식입니다."
                ));
    }
}