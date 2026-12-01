package com.gym.crm.service;

import com.gym.crm.dto.request.TrainingCreateRequest;
import com.gym.crm.dto.response.Training;
import com.gym.crm.entity.TrainingEntity;
import com.gym.crm.exception.InvalidProfileException;
import com.gym.crm.exception.TraineeNotFoundException;
import com.gym.crm.exception.TrainerNotFoundException;
import com.gym.crm.exception.TrainingNotFoundException;
import com.gym.crm.mapper.TrainingMapper;
import com.gym.crm.repository.TraineeRepository;
import com.gym.crm.repository.TrainerRepository;
import com.gym.crm.repository.TrainingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TrainingService {
    private static final Logger log = LoggerFactory.getLogger(TrainingService.class);

    private final TrainingRepository trainingRepository;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final TrainingMapper trainingMapper;

    public TrainingService(TrainingRepository trainingRepository,
                           TraineeRepository traineeRepository,
                           TrainerRepository trainerRepository,
                           TrainingMapper trainingMapper) {
        this.trainingRepository = trainingRepository;
        this.traineeRepository = traineeRepository;
        this.trainerRepository = trainerRepository;
        this.trainingMapper = trainingMapper;
    }

    public Training createTraining(TrainingCreateRequest request) {
        validateCreate(request);

        traineeRepository.findById(request.traineeId())
                .orElseThrow(() -> new TraineeNotFoundException(request.traineeId()));
        trainerRepository.findById(request.trainerId())
                .orElseThrow(() -> new TrainerNotFoundException(request.trainerId()));

        TrainingEntity training = trainingMapper.toEntity(request);
        TrainingEntity created = trainingRepository.save(training);
        log.info("Created training id={}", created.getId());
        return trainingMapper.toResponse(created);
    }

    public Training selectTraining(long id) {
        return trainingRepository.findById(id)
                .map(trainingMapper::toResponse)
                .orElseThrow(() -> new TrainingNotFoundException(id));
    }

    private void validateCreate(TrainingCreateRequest request) {
        if (request.traineeId() <= 0) {
            throw new InvalidProfileException("Training trainee ID must be positive");
        }
        if (request.trainerId() <= 0) {
            throw new InvalidProfileException("Training trainer ID must be positive");
        }
        if (request.name().isBlank()) {
            throw new InvalidProfileException("Training name must not be blank");
        }
        if (request.durationMinutes() <= 0) {
            throw new InvalidProfileException("Training duration must be positive");
        }
    }
}
