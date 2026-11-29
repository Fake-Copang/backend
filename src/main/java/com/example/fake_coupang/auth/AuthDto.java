package com.example.fake_coupang.auth;

import com.example.fake_coupang.user.User;

public final class AuthDto {

    private AuthDto() {}

    public record LoginRequest(
            String email,
            String password
    ) {}

    public record SignupRequest(
            String email,
            String password,
            String nickname
    ) {}

    public record UserResponse(
            Long id,
            String email,
            String nickname
    ) {
        public static UserResponse from(User user) {
            return new UserResponse(
                    user.getId(),
                    user.getEmail(),
                    user.getNickname()
            );
        }
    }

    public record EmailCheckResponse(
            boolean available
    ) {}

    public record ErrorResponse(
            String code,
            String message
    ) {}

    public record CsrfResponse(
            String headerName,
            String token
    ) {}
}