package com.antomino678.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record UpdateDoctorDto(
        @NotBlank(message = "First name must not be blank") @Schema(example = "anna") String firstName,
        @NotBlank(message = "Last name must not be blank") @Schema(example = "nowak") String lastName,
        @NotBlank(message = "Speciality must not be blank") @Schema(example = "dentysta") String speciality) {
}
