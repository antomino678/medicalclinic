package com.antomino678.medicalclinic.service;

import com.antomino678.medicalclinic.dto.BookVisitDto;
import com.antomino678.medicalclinic.dto.CreateVisitDto;
import com.antomino678.medicalclinic.dto.PageDto;
import com.antomino678.medicalclinic.dto.VisitDto;
import com.antomino678.medicalclinic.exception.*;
import com.antomino678.medicalclinic.mapper.VisitMapper;
import com.antomino678.medicalclinic.model.Doctor;
import com.antomino678.medicalclinic.model.Facility;
import com.antomino678.medicalclinic.model.Patient;
import com.antomino678.medicalclinic.model.Visit;
import com.antomino678.medicalclinic.repository.DoctorRepository;
import com.antomino678.medicalclinic.repository.FacilityRepository;
import com.antomino678.medicalclinic.repository.PatientRepository;
import com.antomino678.medicalclinic.repository.VisitRepository;
import com.antomino678.medicalclinic.util.EmailNormalizer;
import com.antomino678.medicalclinic.util.VisitTimeValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@RequiredArgsConstructor
@Service
public class VisitService {
    private final VisitRepository visitRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final FacilityRepository facilityRepository;
    private final VisitMapper visitMapper;

    public PageDto<VisitDto> getVisits(Pageable pageable) {
        log.debug("Fetching visits, page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        return PageDto.from(visitRepository.findAll(pageable)
                .map(visitMapper::toDto));
    }

    public VisitDto getVisit(Long id) {
        log.debug("Fetching visit with id: {}", id);
        return visitRepository.findById(id)
                .map(visitMapper::toDto)
                .orElseThrow(() -> new VisitNotFoundException(id));
    }

    @Transactional
    public VisitDto addVisit(CreateVisitDto createVisitDto) {
        log.info("Process of adding visit for doctor with id: {} started", createVisitDto.doctorId());
        VisitTimeValidator.validate(createVisitDto.startTime(), createVisitDto.endTime());
        Doctor doctor = doctorRepository.findById(createVisitDto.doctorId())
                .orElseThrow(() -> new DoctorNotFoundException(createVisitDto.doctorId()));
        Facility facility = facilityRepository.findById(createVisitDto.facilityId())
                .orElseThrow(() -> new FacilityNotFoundException(createVisitDto.facilityId()));
        validateDoctorWorksInFacility(doctor, facility);
        validateDoctorAvailability(doctor.getId(), createVisitDto.startTime(), createVisitDto.endTime());
        Visit visit = new Visit(createVisitDto.startTime(), createVisitDto.endTime(), doctor, facility);
        Visit savedVisit = visitRepository.save(visit);
        log.info("Process of adding visit with id: {} finished", savedVisit.getId());
        return visitMapper.toDto(savedVisit);
    }

    @Transactional
    public VisitDto registerPatient(Long id, BookVisitDto bookVisitDto) {
        log.info("Process of booking visit with id: {} started", id);
        Visit visit = visitRepository.findById(id)
                .orElseThrow(() -> new VisitNotFoundException(id));
        if (visit.isBooked()) {
            throw new VisitAlreadyBookedException(id);
        }
        VisitTimeValidator.validateNotInPast(visit.getStartTime());
        String email = EmailNormalizer.normalize(bookVisitDto.patientEmail());
        Patient patient = patientRepository.findByUserEmail(email)
                .orElseThrow(() -> new PatientNotFoundException(email));
        visit.assignPatient(patient);
        Visit savedVisit = visitRepository.save(visit);
        log.info("Process of booking visit with id: {} finished", id);
        return visitMapper.toDto(savedVisit);
    }

    public PageDto<VisitDto> getPatientVisits(String rawEmail, Pageable pageable) {
        String email = EmailNormalizer.normalize(rawEmail);
        log.debug("Fetching visits of patient with email: {}, page: {}, size: {}",
                email, pageable.getPageNumber(), pageable.getPageSize());
        if (!patientRepository.existsByUserEmail(email)) {
            throw new PatientNotFoundException(email);
        }
        return PageDto.from(visitRepository.findByPatientUserEmail(email, pageable)
                .map(visitMapper::toDto));
    }

    private void validateDoctorAvailability(Long doctorId, LocalDateTime startTime, LocalDateTime endTime) {
        if (visitRepository.existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(doctorId, endTime, startTime)) {
            throw new VisitOverlapsException(doctorId, startTime, endTime);
        }
    }

    private void validateDoctorWorksInFacility(Doctor doctor, Facility facility) {
        if (!doctor.getFacilities().contains(facility)) {
            throw new DoctorNotAssignedToFacilityException(doctor.getId(), facility.getId());
        }
    }
}

