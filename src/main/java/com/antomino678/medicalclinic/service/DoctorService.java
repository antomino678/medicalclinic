package com.antomino678.medicalclinic.service;

import com.antomino678.medicalclinic.dto.*;
import com.antomino678.medicalclinic.exception.*;
import com.antomino678.medicalclinic.mapper.DoctorMapper;
import com.antomino678.medicalclinic.model.Doctor;
import com.antomino678.medicalclinic.model.Facility;
import com.antomino678.medicalclinic.model.User;
import com.antomino678.medicalclinic.repository.DoctorRepository;
import com.antomino678.medicalclinic.repository.FacilityRepository;
import com.antomino678.medicalclinic.repository.UserRepository;
import com.antomino678.medicalclinic.repository.VisitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DoctorService {
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final FacilityRepository facilityRepository;
    private final VisitRepository visitRepository;
    private final DoctorMapper doctorMapper;

    public PageDto<DoctorDto> getDoctors(Pageable pageable) {
        log.debug("Fetching doctors, page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        return PageDto.from(doctorRepository.findAll(pageable)
                .map(doctorMapper::toDto));
    }

    public DoctorDto getDoctor(Long id) {
        log.debug("Fetching doctor with id: {}", id);
        return doctorRepository.findById(id)
                .map(doctorMapper::toDto)
                .orElseThrow(() -> new DoctorNotFoundException(id));
    }

    public DoctorDto addDoctor(CreateDoctorDto createDoctorDto) {
        log.info("Process of adding doctor for user with id: {} started", createDoctorDto.userId());
        User user = userRepository.findById(createDoctorDto.userId())
                .orElseThrow(() -> new UserNotFoundException(createDoctorDto.userId()));
        if (doctorRepository.existsByUserId(createDoctorDto.userId())) {
            throw new DoctorAlreadyExistsException(createDoctorDto.userId());
        }
        Doctor doctor = doctorMapper.toDoctor(user, createDoctorDto);
        Doctor savedDoctor = doctorRepository.save(doctor);
        log.info("Process of adding doctor with id: {} finished", savedDoctor.getId());
        return doctorMapper.toDto(savedDoctor);
    }

    public void deleteDoctor(Long id) {
        log.info("Process of deleting doctor with id: {} started", id);
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new DoctorNotFoundException(id));
        if (visitRepository.existsByDoctorId(id)) {
            throw new DoctorHasVisitsException(id);
        }
        doctorRepository.delete(doctor);
        log.info("Process of deleting doctor with id: {} finished", id);
    }

    public DoctorDto updateDoctor(Long id, UpdateDoctorDto updateDoctorDto) {
        log.info("Process of updating doctor with id: {} started", id);
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new DoctorNotFoundException(id));
        doctor.update(doctorMapper.toDoctor(updateDoctorDto));
        Doctor savedDoctor = doctorRepository.save(doctor);
        log.info("Process of updating doctor with id: {} finished", id);
        return doctorMapper.toDto(savedDoctor);
    }

    @Transactional
    public DoctorDto addFacility(Long doctorId, Long facilityId) {
        log.info("Process of adding facility with id {} to doctor with id: {} started", facilityId, doctorId);
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new DoctorNotFoundException(doctorId));
        Facility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() -> new FacilityNotFoundException(facilityId));
        if (doctor.getFacilities().contains(facility)) {
            throw new DoctorAlreadyAssignedException(doctorId, facilityId);
        }
        doctor.addFacility(facility);
        Doctor savedDoctor = doctorRepository.save(doctor);
        log.info("Process of adding facility with id {} to doctor with id: {} finished", facilityId, doctorId);
        return doctorMapper.toDto(savedDoctor);
    }
}
