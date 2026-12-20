package com.gym.crm.service;

import com.gym.crm.dto.request.Credentials;
import com.gym.crm.dto.request.TraineeCreateRequest;
import com.gym.crm.dto.request.TraineeUpdateRequest;
import com.gym.crm.dto.response.Trainee;
import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.entity.UserEntity;
import com.gym.crm.exception.TraineeNotFoundException;
import com.gym.crm.mapper.TraineeMapper;
import com.gym.crm.repository.TraineeRepository;
import com.gym.crm.repository.TrainingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TraineeService {
    private static final Logger log = LoggerFactory.getLogger(TraineeService.class);

    private TraineeRepository traineeRepository;
    private TrainingRepository trainingRepository;
    private CredentialService credentialService;
    private TraineeMapper traineeMapper;

    @Autowired
    public void setTraineeRepository(TraineeRepository traineeRepository) { this.traineeRepository = traineeRepository; }

    @Autowired
    public void setTrainingRepository(TrainingRepository trainingRepository) { this.trainingRepository = trainingRepository; }

    @Autowired
    public void setCredentialService(CredentialService credentialService) { this.credentialService = credentialService; }

    @Autowired
    public void setTraineeMapper(TraineeMapper traineeMapper) { this.traineeMapper = traineeMapper; }

    public Trainee createProfile(TraineeCreateRequest request) {
        Credentials credentials = credentialService.generate(request.firstName(), request.lastName());

        UserEntity user = new UserEntity(request.firstName().trim(), request.lastName().trim(),
                credentials.username(), credentials.password(), true);
        TraineeEntity trainee = traineeMapper.toEntity(request, user);
        TraineeEntity created = traineeRepository.save(trainee);

        log.info("Created trainee profile id={}", created.getId());
        return traineeMapper.toResponse(created);
    }

    public Trainee updateProfile(long id, TraineeUpdateRequest request) {
        TraineeEntity trainee = traineeRepository.findById(id)
                .orElseThrow(() -> new TraineeNotFoundException(id));

        TraineeEntity updatedTrainee = traineeMapper.updateEntity(request, trainee);
        TraineeEntity updated = traineeRepository.save(updatedTrainee);

        log.info("Updated trainee profile id={}", id);
        return traineeMapper.toResponse(updated);
    }

    public void deleteProfile(String username) {
        TraineeEntity trainee = traineeRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new TraineeNotFoundException(username));

        trainingRepository.deleteByTraineeId(trainee.getId());
        traineeRepository.deleteByUsernameIgnoreCase(username);
        log.info("Deleted trainee profile username={}", username);
    }

    public Trainee selectProfile(String username) {
        return traineeRepository.findByUsernameIgnoreCase(username)
                .map(traineeMapper::toResponse)
                .orElseThrow(() -> new TraineeNotFoundException(username));
    }
}
