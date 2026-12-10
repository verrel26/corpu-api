package com.corpu.corpu_api.service;

import org.springframework.stereotype.Service;

import com.corpu.corpu_api.component.AuthContext;
import com.corpu.corpu_api.dto.ProfileResponse;
import com.corpu.corpu_api.entity.Employee;

@Service
public class ProfileService {
    private final AuthContext authContext;
    private final RedisSessionService redisSessionService;

    public ProfileService(AuthContext authContext, RedisSessionService redisSessionService) {
        this.authContext = authContext;
        this.redisSessionService = redisSessionService;
    }

    public ProfileResponse getProfile(String nipHeader) {
        Employee e = authContext.requireUser(nipHeader);
        return new ProfileResponse(e.getNip(), e.getName(), e.getEmail(),
                e.getDepartment(), e.getRole(),
                redisSessionService.isActive(e.getNip()));
    }
}
