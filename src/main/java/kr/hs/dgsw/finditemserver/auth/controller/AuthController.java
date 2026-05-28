package kr.hs.dgsw.finditemserver.auth.controller;

import jakarta.validation.Valid;
import kr.hs.dgsw.finditemserver.auth.dto.AuthResponse;
import kr.hs.dgsw.finditemserver.auth.dto.LoginRequest;
import kr.hs.dgsw.finditemserver.auth.dto.SignupRequest;
import kr.hs.dgsw.finditemserver.auth.dto.TokenRefreshRequest;
import kr.hs.dgsw.finditemserver.auth.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse signup(@Valid @RequestBody SignupRequest request) {
        return authService.signup(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody TokenRefreshRequest request) {
        return authService.refresh(request);
    }
}
