package com.antomino678.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateDoctorDto(
        @NotBlank(message = "First name must not be blank") @Schema(example = "anna") String firstName,
        @NotBlank(message = "Last name must not be blank") @Schema(example = "nowak") String lastName,
        @NotBlank(message = "Speciality must not be blank") @Schema(example = "kardiolog") String speciality,
        @NotNull(message = "User id must not be null") @Schema(example = "2") Long userId) {
}
