package com.corpu.corpu_api.dto;

import com.corpu.corpu_api.enums.Role;

public record ProfileResponse(String nip, String name, String email, String department, Role role,
        boolean sessionActive) {
}
