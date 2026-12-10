package com.corpu.corpu_api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ScoreRequest(@NotNull @Min(0) @Max(100) Integer score) {
}
