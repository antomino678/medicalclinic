package com.antomino678.medicalclinic.service;

import com.antomino678.medicalclinic.dto.ChangePasswordDto;
import com.antomino678.medicalclinic.dto.CreateUserDto;
import com.antomino678.medicalclinic.dto.PageDto;
import com.antomino678.medicalclinic.dto.UserDto;
import com.antomino678.medicalclinic.exception.UserAlreadyExistsException;
import com.antomino678.medicalclinic.exception.UserHasDoctorException;
import com.antomino678.medicalclinic.exception.UserHasPatientException;
import com.antomino678.medicalclinic.exception.UserNotFoundException;
import com.antomino678.medicalclinic.mapper.UserMapper;
import com.antomino678.medicalclinic.model.User;
import com.antomino678.medicalclinic.repository.DoctorRepository;
import com.antomino678.medicalclinic.repository.PatientRepository;
import com.antomino678.medicalclinic.repository.UserRepository;
import com.antomino678.medicalclinic.util.EmailNormalizer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class UserService {
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final UserMapper userMapper;

    public PageDto<UserDto> getUsers(Pageable pageable) {
        log.debug("Fetching users, page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        return PageDto.from(userRepository.findAll(pageable)
                .map(userMapper::toDto));
    }

    public UserDto getUser(String rawEmail) {
        String email = EmailNormalizer.normalize(rawEmail);
        log.debug("Fetching user with email: {}", email);
        return userRepository.findUserByEmail(email)
                .map(userMapper::toDto)
                .orElseThrow(() -> new UserNotFoundException(email));
    }

    public UserDto addUser(CreateUserDto createUserDto) {
        String email = EmailNormalizer.normalize(createUserDto.email());
        log.info("Process of adding user with email: {} started", email);
        if (userRepository.findUserByEmail(email).isPresent()) {
            throw new UserAlreadyExistsException(email);
        }
        User user = new User(email, createUserDto.password());
        User savedUser = userRepository.save(user);
        log.info("Process of adding user with id: {} finished", savedUser.getId());
        return userMapper.toDto(savedUser);
    }

    public void deleteUser(String rawEmail) {
        String email = EmailNormalizer.normalize(rawEmail);
        log.info("Process of removing user with email: {} started", email);
        User user = userRepository.findUserByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));
        if (patientRepository.existsByUserId(user.getId())) {
            throw new UserHasPatientException(email);
        }
        if (doctorRepository.existsByUserId(user.getId())) {
            throw new UserHasDoctorException(email);
        }
        userRepository.delete(user);
        log.info("Process of removing user with email: {} finished", email);
    }

    public void changePassword(String rawEmail, ChangePasswordDto changePasswordDto) {
        String email = EmailNormalizer.normalize(rawEmail);
        log.info("Process of changing password for user with email: {} started", email);
        User user = userRepository.findUserByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));
        user.changePassword(changePasswordDto.newPassword());
        userRepository.save(user);
        log.info("Process of changing password for user with email: {} finished", email);
    }

}
