package com.antomino678.medicalclinic.exception;

import org.springframework.http.HttpStatus;

public class PatientHasVisitsException extends MedicalClinicException {
    public PatientHasVisitsException(String email) {
        super("Patient with email " + email + " has visits and cannot be deleted", HttpStatus.CONFLICT);
    }
}
