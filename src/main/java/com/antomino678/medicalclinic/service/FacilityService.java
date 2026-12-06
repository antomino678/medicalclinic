package com.antomino678.medicalclinic.service;

import com.antomino678.medicalclinic.dto.CreateFacilityDto;
import com.antomino678.medicalclinic.dto.FacilityDto;
import com.antomino678.medicalclinic.dto.PageDto;
import com.antomino678.medicalclinic.exception.FacilityAlreadyExistsException;
import com.antomino678.medicalclinic.exception.FacilityNotFoundException;
import com.antomino678.medicalclinic.mapper.FacilityMapper;
import com.antomino678.medicalclinic.model.Facility;
import com.antomino678.medicalclinic.repository.FacilityRepository;
import com.antomino678.medicalclinic.util.FacilityNameNormalizer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FacilityService {
    private final FacilityRepository facilityRepository;
    private final FacilityMapper facilityMapper;

    public PageDto<FacilityDto> getFacilities(Pageable pageable) {
        log.debug("Fetching facilities, page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        return PageDto.from(facilityRepository.findAll(pageable)
                .map(facilityMapper::toDto));
    }

    public FacilityDto getFacility(Long id) {
        log.debug("Fetching facility with id: {}", id);
        return facilityRepository.findById(id)
                .map(facilityMapper::toDto)
                .orElseThrow(() -> new FacilityNotFoundException(id));
    }

    public FacilityDto addFacility(CreateFacilityDto createFacilityDto) {
        String name = FacilityNameNormalizer.normalize(createFacilityDto.name());
        log.info("Process of adding facility with name: {} started", name);
        if (facilityRepository.existsByNameIgnoreCase(name)) {
            throw new FacilityAlreadyExistsException(name);
        }
        Facility facility = facilityMapper.toFacility(name, createFacilityDto);
        Facility savedFacility = facilityRepository.save(facility);
        log.info("Process of adding facility with id: {} finished", savedFacility.getId());
        return facilityMapper.toDto(savedFacility);
    }
}
