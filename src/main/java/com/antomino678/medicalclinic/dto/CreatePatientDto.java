package com.antomino678.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreatePatientDto(
        @NotNull(message = "User id must not be null") @Schema(example = "1") Long userId,
        @NotBlank(message = "Id card number must not be blank") @Schema(example = "SAD1123123") String idCardNo,
        @NotBlank(message = "First name must not be blank") @Schema(example = "jan") String firstName,
        @NotBlank(message = "Last name must not be blank") @Schema(example = "kowalski") String lastName,
        @NotBlank(message = "Phone number must not be blank") @Schema(example = "123123123") String phoneNumber,
        @NotNull(message = "Birthday must not be null") @Schema(example = "2005-05-12") LocalDate birthday) {
}
