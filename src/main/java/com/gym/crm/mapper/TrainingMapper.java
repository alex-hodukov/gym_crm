package com.gym.crm.mapper;

import com.gym.crm.dto.request.TrainingCreateRequest;
import com.gym.crm.dto.response.Training;
import com.gym.crm.entity.TrainingEntity;
import org.springframework.stereotype.Component;

@Component
public class TrainingMapper {
    public TrainingEntity toEntity(TrainingCreateRequest request) {
        return new TrainingEntity(
                request.traineeId(),
                request.trainerId(),
                request.name(),
                request.trainingType(),
                request.trainingDate(),
                request.durationMinutes());
    }

    public Training toResponse(TrainingEntity training) {
        return new Training(
                training.getId(),
                training.getTraineeId(),
                training.getTrainerId(),
                training.getName(),
                training.getTrainingType(),
                training.getTrainingDate(),
                training.getDurationMinutes());
    }
}

