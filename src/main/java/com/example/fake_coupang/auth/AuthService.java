package com.example.fake_coupang.auth;

import com.example.fake_coupang.user.User;
import com.example.fake_coupang.user.UserRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 로그인
    @Transactional(readOnly = true)
    public AuthDto.UserResponse login(
            AuthDto.LoginRequest request
    ) {
        if (request == null) {
            throw invalidInput("로그인 정보가 없습니다.");
        }

        String email = normalizeEmail(request.email());

        validatePassword(request.password());

        User user = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() -> new AuthException(
                        HttpStatus.NOT_FOUND,
                        "USER_NOT_FOUND",
                        "존재하지 않는 이메일입니다."
                ));

        if (!passwordEncoder.matches(
                request.password(),
                user.getPassword()
        )) {
            throw new AuthException(
                    HttpStatus.UNAUTHORIZED,
                    "INVALID_PASSWORD",
                    "이메일이나 비밀번호가 올바르지 않습니다."
            );
        }

        return AuthDto.UserResponse.from(user);
    }

    // 이메일 중복 확인
    @Transactional(readOnly = true)
    public AuthDto.EmailCheckResponse checkEmail(
            String email
    ) {
        String normalizedEmail = normalizeEmail(email);

        boolean available =
                !userRepository.existsByEmailIgnoreCase(
                        normalizedEmail
                );

        return new AuthDto.EmailCheckResponse(available);
    }

    // 회원가입
    @Transactional
    public AuthDto.UserResponse signup(
            AuthDto.SignupRequest request
    ) {
        if (request == null) {
            throw invalidInput("회원가입 정보가 없습니다.");
        }

        String email = normalizeEmail(request.email());

        validatePassword(request.password());

        String nickname = request.nickname();

        if (nickname == null
                || nickname.isBlank()
                || nickname.length() > 50) {
            throw invalidInput(
                    "닉네임은 1자 이상 50자 이하여야 합니다."
            );
        }

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw duplicateEmail();
        }

        String encodedPassword =
                passwordEncoder.encode(request.password());

        User user = User.create(
                email,
                encodedPassword,
                nickname.trim()
        );

        try {
            User savedUser = userRepository.saveAndFlush(user);

            return AuthDto.UserResponse.from(savedUser);

        } catch (DataIntegrityViolationException e) {

            Throwable cause = e.getMostSpecificCause();

            if (cause instanceof java.sql.SQLException sql
                    && "23505".equals(sql.getSQLState())) {

                String detail = sql.getMessage();

                if (detail != null
                        && detail.toLowerCase(Locale.ROOT)
                        .contains("email")) {
                    throw duplicateEmail();
                }
            }

            throw e;
        }
    }

    // 현재 로그인한 사용자 조회
    @Transactional(readOnly = true)
    public AuthDto.UserResponse getMe(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthException(
                        HttpStatus.UNAUTHORIZED,
                        "UNAUTHORIZED",
                        "로그인이 필요합니다."
                ));

        return AuthDto.UserResponse.from(user);
    }

    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw invalidInput("이메일을 입력해 주세요.");
        }

        String normalized = email.trim()
                .toLowerCase(Locale.ROOT);

        if (normalized.length() > 255
                || !normalized.matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
        )) {
            throw invalidInput(
                    "올바른 이메일 형식이 아닙니다."
            );
        }

        return normalized;
    }

    private void validatePassword(String password) {

        if (password == null || password.isBlank()) {
            throw invalidInput("비밀번호를 입력해 주세요.");
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw invalidInput("비밀번호가 너무 깁니다.");
        }
    }

    private AuthException invalidInput(String message) {
        return new AuthException(
                HttpStatus.BAD_REQUEST,
                "INVALID_INPUT",
                message
        );
    }

    private AuthException duplicateEmail() {
        return new AuthException(
                HttpStatus.CONFLICT,
                "DUPLICATE_EMAIL",
                "이미 가입된 이메일입니다."
        );
    }
}