package com.gym.crm.service;

import com.gym.crm.domain.Credentials;
import com.gym.crm.dto.request.TraineeCreateRequest;
import com.gym.crm.dto.request.TraineeUpdateRequest;
import com.gym.crm.dto.response.Trainee;
import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.entity.UserEntity;
import com.gym.crm.exception.InvalidProfileException;
import com.gym.crm.exception.TraineeNotFoundException;
import com.gym.crm.mapper.TraineeMapper;
import com.gym.crm.repository.TraineeRepository;
import com.gym.crm.repository.TrainingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TraineeService {
    private static final Logger log = LoggerFactory.getLogger(TraineeService.class);

    private final TraineeRepository traineeRepository;
    private final TrainingRepository trainingRepository;
    private final CredentialService credentialService;
    private final TraineeMapper traineeMapper;

    public TraineeService(TraineeRepository traineeRepository,
                          TrainingRepository trainingRepository,
                          CredentialService credentialService,
                          TraineeMapper traineeMapper) {
        this.traineeRepository = traineeRepository;
        this.trainingRepository = trainingRepository;
        this.credentialService = credentialService;
        this.traineeMapper = traineeMapper;
    }

    public Trainee createProfile(TraineeCreateRequest request) {
        validateCreate(request);
        Credentials credentials = credentialService.generate(request.firstName(), request.lastName());

        UserEntity user = new UserEntity(request.firstName().trim(), request.lastName().trim(),
                credentials.username(), credentials.password(), true);
        TraineeEntity trainee = traineeMapper.toEntity(request, user);
        TraineeEntity created = traineeRepository.save(trainee);

        log.info("Created trainee profile id={}", created.getId());
        return traineeMapper.toResponse(created);
    }

    public Trainee updateProfile(long id, TraineeUpdateRequest request) {
        validateUpdate(request);
        TraineeEntity trainee = traineeRepository.findById(id)
                .orElseThrow(() -> new TraineeNotFoundException(id));

        traineeMapper.updateEntity(request, trainee);
        TraineeEntity updated = traineeRepository.save(trainee);
        log.info("Updated trainee profile id={}", id);
        return traineeMapper.toResponse(updated);
    }

    public void deleteProfile(long id) {
        traineeRepository.findById(id)
                .orElseThrow(() -> new TraineeNotFoundException(id));

        trainingRepository.deleteByTraineeId(id);
        traineeRepository.deleteById(id);
        log.info("Deleted trainee profile id={}", id);
    }

    public Trainee selectProfile(long id) {
        return traineeRepository.findById(id)
                .map(traineeMapper::toResponse)
                .orElseThrow(() -> new TraineeNotFoundException(id));
    }

    private void validateCreate(TraineeCreateRequest request) {
        validateNames(request.firstName(), request.lastName());
    }

    private void validateUpdate(TraineeUpdateRequest request) {
        validateNames(request.firstName(), request.lastName());
    }

    private void validateNames(String firstName, String lastName) {
        if (firstName.isBlank()) {
            throw new InvalidProfileException("Trainee first name must not be blank");
        }
        if (lastName.isBlank()) {
            throw new InvalidProfileException("Trainee last name must not be blank");
        }
    }
}
