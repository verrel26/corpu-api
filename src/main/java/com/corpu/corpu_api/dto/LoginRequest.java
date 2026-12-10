package com.corpu.corpu_api.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank String nip,
        @NotBlank String password) {
}