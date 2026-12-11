package com.gym.crm.service;

import com.gym.crm.dto.request.TrainingCreateRequest;
import com.gym.crm.dto.response.Training;
import com.gym.crm.entity.TrainingEntity;
import com.gym.crm.exception.TraineeNotFoundException;
import com.gym.crm.exception.TrainerNotFoundException;
import com.gym.crm.exception.TrainingNotFoundException;
import com.gym.crm.mapper.TrainingMapper;
import com.gym.crm.repository.TraineeRepository;
import com.gym.crm.repository.TrainerRepository;
import com.gym.crm.repository.TrainingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TrainingService {
    private static final Logger log = LoggerFactory.getLogger(TrainingService.class);

    private TrainingRepository trainingRepository;
    private TraineeRepository traineeRepository;
    private TrainerRepository trainerRepository;
    private TrainingMapper trainingMapper;

    @Autowired
    public void setTrainingRepository(TrainingRepository trainingRepository) { this.trainingRepository = trainingRepository; }

    @Autowired
    public void setTraineeRepository(TraineeRepository traineeRepository) { this.traineeRepository = traineeRepository; }

    @Autowired
    public void setTrainerRepository(TrainerRepository trainerRepository) { this.trainerRepository = trainerRepository; }

    @Autowired
    public void setTrainingMapper(TrainingMapper trainingMapper) { this.trainingMapper = trainingMapper; }

    public Training createTraining(TrainingCreateRequest request) {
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
}
