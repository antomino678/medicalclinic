package com.antomino678.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record CreateUserDto(
        @Schema(example = "jan@test.pl") String email,
        @NotBlank(message = "Password must not be blank") @Schema(example = "haslo123") String password) {
}
