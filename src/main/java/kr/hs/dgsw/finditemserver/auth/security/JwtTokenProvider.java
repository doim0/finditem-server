package kr.hs.dgsw.finditemserver.auth.security;

import kr.hs.dgsw.finditemserver.common.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

@Component
public class JwtTokenProvider {

    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder URL_DECODER = Base64.getUrlDecoder();
    private static final String HEADER = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";

    private final byte[] secret;
    private final long accessTokenExpirationMs;
    private final long refreshTokenExpirationMs;

    public JwtTokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-expiration-ms}") long accessTokenExpirationMs,
            @Value("${jwt.refresh-token-expiration-ms}") long refreshTokenExpirationMs
    ) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.accessTokenExpirationMs = accessTokenExpirationMs;
        this.refreshTokenExpirationMs = refreshTokenExpirationMs;
    }

    public String createAccessToken(Long userId, String email, String role) {
        return createToken(userId, email, role, accessTokenExpirationMs, "access");
    }

    public String createRefreshToken(Long userId, String email, String role) {
        return createToken(userId, email, role, refreshTokenExpirationMs, "refresh");
    }

    public long getRefreshTokenExpirationMs() {
        return refreshTokenExpirationMs;
    }

    public String getEmail(String token) {
        return getClaim(token, "sub");
    }

    public String getType(String token) {
        return getClaim(token, "typ");
    }

    public boolean validateToken(String token) {
        String[] parts = split(token);
        String expectedSignature = sign(parts[0] + "." + parts[1]);
        if (!expectedSignature.equals(parts[2])) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "유효하지 않은 토큰입니다.");
        }

        long expiresAt = Long.parseLong(getClaim(token, "exp"));
        if (Instant.now().getEpochSecond() > expiresAt) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "토큰이 만료되었습니다.");
        }
        return true;
    }

    private String createToken(Long userId, String email, String role, long expirationMs, String type) {
        long now = Instant.now().getEpochSecond();
        long exp = now + expirationMs / 1000;
        String payload = String.format(
                "{\"sub\":\"%s\",\"uid\":%d,\"role\":\"%s\",\"typ\":\"%s\",\"iat\":%d,\"exp\":%d}",
                escape(email), userId, escape(role), type, now, exp
        );

        String encodedHeader = URL_ENCODER.encodeToString(HEADER.getBytes(StandardCharsets.UTF_8));
        String encodedPayload = URL_ENCODER.encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        String unsignedToken = encodedHeader + "." + encodedPayload;
        return unsignedToken + "." + sign(unsignedToken);
    }

    private String getClaim(String token, String key) {
        String[] parts = split(token);
        String payload = new String(URL_DECODER.decode(parts[1]), StandardCharsets.UTF_8);
        String stringPrefix = "\"" + key + "\":\"";
        int stringStart = payload.indexOf(stringPrefix);
        if (stringStart >= 0) {
            int valueStart = stringStart + stringPrefix.length();
            int valueEnd = payload.indexOf('"', valueStart);
            return payload.substring(valueStart, valueEnd);
        }

        String numberPrefix = "\"" + key + "\":";
        int numberStart = payload.indexOf(numberPrefix);
        if (numberStart >= 0) {
            int valueStart = numberStart + numberPrefix.length();
            int valueEnd = payload.indexOf(',', valueStart);
            if (valueEnd < 0) {
                valueEnd = payload.indexOf('}', valueStart);
            }
            return payload.substring(valueStart, valueEnd);
        }

        throw new BusinessException(HttpStatus.UNAUTHORIZED, "토큰 정보를 읽을 수 없습니다.");
    }

    private String[] split(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "유효하지 않은 토큰 형식입니다.");
        }
        return parts;
    }

    private String sign(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return URL_ENCODER.encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("JWT 서명 생성에 실패했습니다.", exception);
        }
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
