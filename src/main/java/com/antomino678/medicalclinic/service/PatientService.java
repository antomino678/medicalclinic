package com.antomino678.medicalclinic.service;

import com.antomino678.medicalclinic.dto.CreatePatientDto;
import com.antomino678.medicalclinic.dto.PageDto;
import com.antomino678.medicalclinic.dto.PatientDto;
import com.antomino678.medicalclinic.dto.UpdatePatientDto;
import com.antomino678.medicalclinic.exception.PatientAlreadyExistsException;
import com.antomino678.medicalclinic.exception.PatientHasVisitsException;
import com.antomino678.medicalclinic.exception.PatientNotFoundException;
import com.antomino678.medicalclinic.exception.UserNotFoundException;
import com.antomino678.medicalclinic.mapper.PatientMapper;
import com.antomino678.medicalclinic.model.Patient;
import com.antomino678.medicalclinic.model.User;
import com.antomino678.medicalclinic.repository.PatientRepository;
import com.antomino678.medicalclinic.repository.UserRepository;
import com.antomino678.medicalclinic.repository.VisitRepository;
import com.antomino678.medicalclinic.util.EmailNormalizer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientService {
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final VisitRepository visitRepository;
    private final PatientMapper patientMapper;

    public PageDto<PatientDto> getPatients(Pageable pageable) {
        log.debug("Fetching patients, page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        return PageDto.from(patientRepository.findAll(pageable)
                .map(patientMapper::toDto));
    }

    public PatientDto getPatient(String rawEmail) {
        String email = EmailNormalizer.normalize(rawEmail);
        log.debug("Fetching patient with email: {}", email);
        return patientRepository.findByUserEmail(email)
                .map(patientMapper::toDto)
                .orElseThrow(() -> new PatientNotFoundException(email));
    }

    public PatientDto addPatient(CreatePatientDto createPatientDto) {
        log.info("Process of adding patient for user with id: {} started", createPatientDto.userId());
        User user = userRepository.findById(createPatientDto.userId())
                .orElseThrow(() -> new UserNotFoundException(createPatientDto.userId()));
        if (patientRepository.existsByUserId(createPatientDto.userId())) {
            throw new PatientAlreadyExistsException(createPatientDto.userId());
        }
        Patient patient = patientMapper.toPatient(user, createPatientDto);
        Patient savedPatient = patientRepository.save(patient);
        log.info("Process of adding patient with id: {} finished", savedPatient.getId());
        return patientMapper.toDto(savedPatient);
    }

    public void deletePatient(String rawEmail) {
        String email = EmailNormalizer.normalize(rawEmail);
        log.info("Process of removing patient with email: {} started", email);
        Patient patient = patientRepository.findByUserEmail(email)
                .orElseThrow(() -> new PatientNotFoundException(email));
        if (visitRepository.existsByPatientId(patient.getId())) {
            throw new PatientHasVisitsException(email);
        }
        patientRepository.delete(patient);
        log.info("Process of removing patient with email: {} finished", email);
    }

    public PatientDto updatePatient(String rawEmail, UpdatePatientDto updatePatientDto) {
        String email = EmailNormalizer.normalize(rawEmail);
        log.info("Process of updating patient with email: {} started", email);
        Patient patient = patientRepository.findByUserEmail(email)
                .orElseThrow(() -> new PatientNotFoundException(email));
        patient.update(patientMapper.toPatient(updatePatientDto));
        PatientDto result = patientMapper.toDto(patientRepository.save(patient));
        log.info("Process of updating patient with email: {} finished", email);
        return result;
    }
}