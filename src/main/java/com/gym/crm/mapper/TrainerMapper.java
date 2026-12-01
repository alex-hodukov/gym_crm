package com.gym.crm.mapper;

import com.gym.crm.dto.request.TrainerCreateRequest;
import com.gym.crm.dto.request.TrainerUpdateRequest;
import com.gym.crm.dto.response.Trainer;
import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class TrainerMapper {
    public TrainerEntity toEntity(TrainerCreateRequest request, UserEntity user) {
        return new TrainerEntity(user, request.specialization());
    }

    public void updateEntity(TrainerUpdateRequest request, TrainerEntity trainer) {
        trainer.setSpecialization(request.specialization());

        UserEntity user = trainer.getUser();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setActive(request.active());
    }

    public Trainer toResponse(TrainerEntity trainer) {
        UserEntity user = trainer.getUser();
        return new Trainer(
                trainer.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getUsername(),
                user.isActive(),
                trainer.getSpecialization());
    }
}

