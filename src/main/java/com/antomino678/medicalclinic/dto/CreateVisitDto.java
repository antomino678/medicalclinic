package com.antomino678.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateVisitDto(
        @Schema(example = "2027-01-15T10:00:00") LocalDateTime startTime,
        @Schema(example = "2027-01-15T10:30:00") LocalDateTime endTime,
        @NotNull(message = "Doctor id must not be null") @Schema(example = "1") Long doctorId,
        @NotNull(message = "Facility id must not be null") @Schema(example = "1") Long facilityId) {
}
