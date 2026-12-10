package com.corpu.corpu_api.controller;

import com.corpu.corpu_api.component.AuthContext;
import com.corpu.corpu_api.service.RedisSessionService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.corpu.corpu_api.entity.Employee;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@RestController
@RequestMapping("/api/metrics")
public class MetricsController {

    public final RedisSessionService redisSessionService;
    public final AuthContext authContext;

    MetricsController(AuthContext authContext, RedisSessionService redisSessionService) {
        this.authContext = authContext;
        this.redisSessionService = redisSessionService;
    }

    @GetMapping("/logged-in-users")
    public Map<String, Object> loggedInUsers(@RequestHeader(value = "X-User-Nip", required = false) String nip) {
        Employee user = authContext.requireUser(nip);

        authContext.requireAdmin(user);

        return Map.of("activeUsers", redisSessionService.countActive(), "timestamp", LocalDateTime.now().toString());
    }

}
