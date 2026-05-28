package kr.hs.dgsw.finditemserver.auth.dto;

public record AuthResponse(
        Long userId,
        String email,
        String nickname,
        String accessToken,
        String refreshToken
) {
}
