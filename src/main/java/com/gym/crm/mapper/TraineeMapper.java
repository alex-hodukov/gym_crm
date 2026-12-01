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

    public void updateEntity(TraineeUpdateRequest request, TraineeEntity trainee) {
        trainee.setDateOfBirth(request.dateOfBirth());
        trainee.setAddress(request.address());

        UserEntity user = trainee.getUser();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setActive(request.active());
    }

    public Trainee toResponse(TraineeEntity trainee) {
        UserEntity user = trainee.getUser();
        return new Trainee(
                trainee.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getUsername(),
                user.isActive(),
                trainee.getDateOfBirth(),
                trainee.getAddress());
    }
}

