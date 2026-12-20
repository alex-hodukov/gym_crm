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

    public TrainerEntity updateEntity(TrainerUpdateRequest request, TrainerEntity trainer) {
        UserEntity existingUser = trainer.getUser();
        UserEntity updatedUser = new UserEntity(
                existingUser.getId(),
                request.firstName(),
                request.lastName(),
                existingUser.getUsername(),
                existingUser.getPassword(),
                existingUser.isActive());

        TrainerEntity updatedTrainer = new TrainerEntity(
                updatedUser,
                trainingTypeService.resolve(request.specialization()));
        updatedTrainer.setId(trainer.getId());

        return updatedTrainer;
    }

    public Trainer toResponse(TrainerEntity trainer) {
        UserEntity user = trainer.getUser();

        return new Trainer(
                trainer.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getUsername(),
                trainer.getSpecialization().getName());
    }
}
