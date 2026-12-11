package com.gym.crm.mapper;

import com.gym.crm.dto.request.TrainingCreateRequest;
import com.gym.crm.dto.response.Training;
import com.gym.crm.entity.TrainingEntity;
import com.gym.crm.service.TrainingTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TrainingMapper {
    private TrainingTypeService trainingTypeService;

    @Autowired
    public void setTrainingTypeService(TrainingTypeService trainingTypeService) {
        this.trainingTypeService = trainingTypeService;
    }

    public TrainingEntity toEntity(TrainingCreateRequest request) {
        return new TrainingEntity(
                request.traineeId(),
                request.trainerId(),
                request.name(),
                trainingTypeService.resolve(request.trainingType()),
                request.trainingDate(),
                request.durationMinutes());
    }

    public Training toResponse(TrainingEntity training) {
        return new Training(
                training.getId(),
                training.getTraineeId(),
                training.getTrainerId(),
                training.getName(),
                training.getTrainingType() == null
                        ? null
                        : training.getTrainingType().getName(),
                training.getTrainingDate(),
                training.getDurationMinutes());
    }
}
