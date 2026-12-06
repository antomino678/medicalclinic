package com.antomino678.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record ChangePasswordDto(
        @NotBlank(message = "New password must not be blank") @Schema(example = "haslo123") String newPassword) {
}
