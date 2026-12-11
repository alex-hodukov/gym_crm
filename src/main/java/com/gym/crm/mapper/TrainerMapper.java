package com.gym.crm.mapper;

import com.gym.crm.dto.request.TrainerCreateRequest;
import com.gym.crm.dto.request.TrainerUpdateRequest;
import com.gym.crm.dto.response.Trainer;
import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.UserEntity;
import com.gym.crm.service.TrainingTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TrainerMapper {
    private TrainingTypeService trainingTypeService;

    @Autowired
    public void setTrainingTypeService(TrainingTypeService trainingTypeService) {
        this.trainingTypeService = trainingTypeService;
    }

    public TrainerEntity toEntity(TrainerCreateRequest request, UserEntity user) {
        return new TrainerEntity(user, trainingTypeService.resolve(request.specialization()));
    }

    public void updateEntity(TrainerUpdateRequest request, TrainerEntity trainer) {
        trainer.setSpecialization(trainingTypeService.resolve(request.specialization()));
    }

    public Trainer toResponse(TrainerEntity trainer) {
        UserEntity user = trainer.getUser();
        return new Trainer(
                trainer.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getUsername(),
                user.isActive(),
                trainer.getSpecialization() == null
                        ? null
                        : trainer.getSpecialization().getName());
    }
}
