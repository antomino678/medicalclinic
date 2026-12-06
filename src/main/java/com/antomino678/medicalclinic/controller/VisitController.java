package com.antomino678.medicalclinic.controller;

import com.antomino678.medicalclinic.dto.BookVisitDto;
import com.antomino678.medicalclinic.dto.CreateVisitDto;
import com.antomino678.medicalclinic.dto.ErrorMessageDto;
import com.antomino678.medicalclinic.dto.PageDto;
import com.antomino678.medicalclinic.dto.VisitDto;
import com.antomino678.medicalclinic.service.VisitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Visits", description = "Visit management and booking")
@RestController
@RequestMapping("/visits")
@RequiredArgsConstructor
public class VisitController {
    private final VisitService visitService;

    @Operation(summary = "Get visits (paginated)",
            description = "Returns all visits, or only visits of the given patient when patientEmail is provided.")
    @ApiResponse(responseCode = "200", description = "Page of visits")
    @ApiResponse(responseCode = "404", description = "Patient not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessageDto.class)))
    @GetMapping
    public PageDto<VisitDto> getVisits(@Parameter(description = "Patient email to filter visits by", example = "jan@test.pl")
                                       @RequestParam(required = false) String patientEmail,
                                       @ParameterObject Pageable pageable) {
        if (patientEmail == null) {
            return visitService.getVisits(pageable);
        }
        return visitService.getPatientVisits(patientEmail, pageable);
    }

    @Operation(summary = "Get visit by id")
    @ApiResponse(responseCode = "200", description = "Visit found")
    @ApiResponse(responseCode = "404", description = "Visit not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessageDto.class)))
    @GetMapping("/{id}")
    public VisitDto getVisit(@Parameter(description = "Visit id", example = "1")
                             @PathVariable Long id) {
        return visitService.getVisit(id);
    }

    @Operation(summary = "Create visit slot for doctor",
            description = "Visit must be in the future, start before end and start/end at a full quarter of an hour.")
    @ApiResponse(responseCode = "201", description = "Visit created")
    @ApiResponse(responseCode = "400", description = "Invalid request data (e.g. visit in the past, not at a full quarter of an hour, missing doctor or facility id)",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessageDto.class)))
    @ApiResponse(responseCode = "404", description = "Doctor not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessageDto.class)))
    @ApiResponse(responseCode = "409", description = "Doctor already has a visit at this time",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessageDto.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VisitDto createVisit(@Valid @RequestBody CreateVisitDto createVisitDto) {
        return visitService.addVisit(createVisitDto);
    }

    @Operation(summary = "Book visit for patient")
    @ApiResponse(responseCode = "200", description = "Visit booked")
    @ApiResponse(responseCode = "400", description = "Invalid request data (e.g. visit in the past or empty patient email)",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessageDto.class)))
    @ApiResponse(responseCode = "404", description = "Visit or patient not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessageDto.class)))
    @ApiResponse(responseCode = "409", description = "Visit is already booked",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessageDto.class)))
    @PatchMapping("/{id}/patient")
    public VisitDto bookVisit(@Parameter(description = "Visit id", example = "1")
                              @PathVariable Long id,
                              @RequestBody BookVisitDto bookVisitDto) {
        return visitService.registerPatient(id, bookVisitDto);
    }
}
