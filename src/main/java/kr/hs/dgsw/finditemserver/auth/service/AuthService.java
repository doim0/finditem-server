package kr.hs.dgsw.finditemserver.auth.service;

import kr.hs.dgsw.finditemserver.auth.dto.AuthResponse;
import kr.hs.dgsw.finditemserver.auth.dto.LoginRequest;
import kr.hs.dgsw.finditemserver.auth.dto.SignupRequest;
import kr.hs.dgsw.finditemserver.auth.dto.TokenRefreshRequest;
import kr.hs.dgsw.finditemserver.auth.entity.RefreshToken;
import kr.hs.dgsw.finditemserver.auth.repository.RefreshTokenRepository;
import kr.hs.dgsw.finditemserver.auth.security.JwtTokenProvider;
import kr.hs.dgsw.finditemserver.common.BusinessException;
import kr.hs.dgsw.finditemserver.user.entity.User;
import kr.hs.dgsw.finditemserver.user.entity.UserRole;
import kr.hs.dgsw.finditemserver.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtTokenProvider jwtTokenProvider
    ) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException(HttpStatus.CONFLICT, "이미 사용 중인 이메일입니다.");
        }

        User user = userRepository.save(new User(
                request.email(),
                passwordEncoder.encode(request.password()),
                request.nickname(),
                UserRole.ROLE_USER
        ));
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "로그인 정보가 올바르지 않습니다."));
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(TokenRefreshRequest request) {
        jwtTokenProvider.validateToken(request.refreshToken());
        if (!"refresh".equals(jwtTokenProvider.getType(request.refreshToken()))) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "RefreshToken이 아닙니다.");
        }

        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "저장되지 않은 RefreshToken입니다."));
        if (refreshToken.isExpired()) {
            refreshTokenRepository.delete(refreshToken);
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "RefreshToken이 만료되었습니다.");
        }

        return issueTokens(refreshToken.getUser());
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtTokenProvider.createAccessToken(user.getId(), user.getEmail(), user.getRole().name());
        String refreshToken = jwtTokenProvider.createRefreshToken(user.getId(), user.getEmail(), user.getRole().name());
        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(jwtTokenProvider.getRefreshTokenExpirationMs() / 1000);
        refreshTokenRepository.save(new RefreshToken(user, refreshToken, expiresAt));
        return new AuthResponse(user.getId(), user.getEmail(), user.getNickname(), accessToken, refreshToken);
    }
}
