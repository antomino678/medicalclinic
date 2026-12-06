package com.antomino678.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record CreateFacilityDto(
        @NotBlank(message = "Facility name must not be blank") @Schema(example = "przychodnia") String name,
        @NotBlank(message = "City must not be blank") @Schema(example = "warszawa") String city,
        @NotBlank(message = "Zip code must not be blank") @Schema(example = "00-001") String zipCode,
        @NotBlank(message = "Street must not be blank") @Schema(example = "polna") String street,
        @NotBlank(message = "Building number must not be blank") @Schema(example = "10") String buildingNumber) {
}
