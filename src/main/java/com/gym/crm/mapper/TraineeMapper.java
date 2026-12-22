package com.gym.crm.mapper;

import com.gym.crm.dto.request.TraineeCreateRequest;
import com.gym.crm.dto.request.TraineeUpdateRequest;
import com.gym.crm.dto.response.Trainee;
import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class TraineeMapper {
    public TraineeEntity toEntity(TraineeCreateRequest request, UserEntity user) {
        return new TraineeEntity(user, request.dateOfBirth(), request.address());
    }

    public TraineeEntity updateEntity(TraineeUpdateRequest request, TraineeEntity trainee) {
        UserEntity existingUser = trainee.getUser();
        UserEntity updatedUser = new UserEntity(
                existingUser.getId(),
                request.firstName(),
                request.lastName(),
                existingUser.getUsername(),
                existingUser.getPassword(),
                existingUser.isActive());

        TraineeEntity updatedTrainee = new TraineeEntity(
                updatedUser,
                request.dateOfBirth(),
                request.address());
        updatedTrainee.setId(trainee.getId());

        return updatedTrainee;
    }

    public Trainee toResponse(TraineeEntity trainee) {
        UserEntity user = trainee.getUser();

        return new Trainee(
                trainee.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getUsername(),
                trainee.getDateOfBirth(),
                trainee.getAddress());
    }
}

