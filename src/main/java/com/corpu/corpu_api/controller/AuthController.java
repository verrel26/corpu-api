package com.corpu.corpu_api.controller;

import com.corpu.corpu_api.component.AuthContext;
import com.corpu.corpu_api.service.RedisSessionService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.corpu.corpu_api.dto.LoginRequest;
import com.corpu.corpu_api.dto.LoginResponse;
import com.corpu.corpu_api.service.AuthService;

import jakarta.validation.Valid;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RedisSessionService redisSessionService;
    private final AuthContext authContext;
    private final AuthService authService;

    public AuthController(AuthService authService, AuthContext authContext, RedisSessionService redisSessionService) {
        this.authService = authService;
        this.authContext = authContext;
        this.redisSessionService = redisSessionService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/logout")
    public Map<String, Object> logout(
            @RequestHeader(value = "X-User-Nip", required = false) String nip) {
        authContext.requireUser(nip);
        redisSessionService.remove(nip);
        return Map.of("message", "Logged out");
    }

}
