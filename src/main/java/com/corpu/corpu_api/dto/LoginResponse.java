package com.corpu.corpu_api.dto;

import com.corpu.corpu_api.enums.Role;

public record LoginResponse(
        String nip,
        String name,
        Role role,
        String sessionId) {
}
