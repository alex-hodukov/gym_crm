package com.gym.crm.mapper;

import com.gym.crm.domain.TrainingType;
import com.gym.crm.dto.request.TrainerCreateRequest;
import com.gym.crm.dto.request.TrainerUpdateRequest;
import com.gym.crm.dto.response.Trainer;
import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class TrainerMapperTest {

    private TrainerMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new TrainerMapper();
    }

    @Test
    void toEntityMapsCreateRequestAndUser() {
        UserEntity user = new UserEntity("Alex", "Brown", "Alex.Brown", "password", true);
        TrainerCreateRequest request = new TrainerCreateRequest("Alex", "Brown", TrainingType.FITNESS);

        TrainerEntity entity = mapper.toEntity(request, user);

        assertSame(user, entity.getUser());
        assertEquals(TrainingType.FITNESS, entity.getSpecialization());
    }

    @Test
    void updateEntityUpdatesSpecialization() {
        TrainerEntity entity = new TrainerEntity(
                new UserEntity("Alex", "Brown", "Alex.Brown", "password", true),
                TrainingType.CARDIO);
        TrainerUpdateRequest request = new TrainerUpdateRequest(
                "Ignored", "Ignored", TrainingType.STRENGTH, false);

        mapper.updateEntity(request, entity);

        assertEquals(TrainingType.STRENGTH, entity.getSpecialization());
        assertEquals("Alex", entity.getUser().getFirstName());
        assertEquals(true, entity.getUser().isActive());
    }

    @Test
    void toResponseMapsEntityAndUser() {
        UserEntity user = new UserEntity("Maria", "Green", "Maria.Green", "secret", false);
        TrainerEntity entity = new TrainerEntity(user, TrainingType.YOGA);
        entity.setId(17);

        Trainer response = mapper.toResponse(entity);

        assertEquals(17, response.id());
        assertEquals("Maria", response.firstName());
        assertEquals("Green", response.lastName());
        assertEquals("Maria.Green", response.username());
        assertEquals(false, response.active());
        assertEquals(TrainingType.YOGA, response.specialization());
    }
}

