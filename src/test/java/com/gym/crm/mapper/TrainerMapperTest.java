package com.gym.crm.mapper;

import com.gym.crm.entity.TrainingType;
import com.gym.crm.entity.TrainingTypeEntity;
import com.gym.crm.dto.request.TrainerCreateRequest;
import com.gym.crm.dto.request.TrainerUpdateRequest;
import com.gym.crm.dto.response.Trainer;
import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.UserEntity;
import com.gym.crm.service.TrainingTypeService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;

class TrainerMapperTest {

    private TrainerMapper mapper;

    @BeforeEach
    void setUp() {
        Map<Long, TrainingTypeEntity> trainingTypes = new ConcurrentHashMap<>();
        for (TrainingType type : TrainingType.values()) {
            long id = type.ordinal() + 1L;
            trainingTypes.put(id, new TrainingTypeEntity(id, type));
        }
        mapper = new TrainerMapper();
        mapper.setTrainingTypeService(new TrainingTypeService(trainingTypes));
    }

    @Test
    void toEntityMapsCreateRequestAndUser() {
        UserEntity user = new UserEntity("Alex", "Brown", "Alex.Brown", "password", true);
        TrainerCreateRequest request = new TrainerCreateRequest("Alex", "Brown", TrainingType.FITNESS);

        TrainerEntity entity = mapper.toEntity(request, user);

        assertSame(user, entity.getUser());
        assertEquals(TrainingType.FITNESS, entity.getSpecialization().getName());
    }

    @Test
    void updateEntityUpdatesSpecialization() {
        TrainerEntity entity = new TrainerEntity(
                new UserEntity("Alex", "Brown", "Alex.Brown", "password", true),
                new TrainingTypeEntity(5, TrainingType.CARDIO));
        TrainerUpdateRequest request = new TrainerUpdateRequest(
                "Ignored", "Ignored", TrainingType.STRENGTH, false);

        mapper.updateEntity(request, entity);

        assertEquals(TrainingType.STRENGTH, entity.getSpecialization().getName());
        assertEquals("Alex", entity.getUser().getFirstName());
        assertTrue(entity.getUser().isActive());
    }

    @Test
    void toResponseMapsEntityAndUser() {
        UserEntity user = new UserEntity("Maria", "Green", "Maria.Green", "secret", false);
        TrainerEntity entity = new TrainerEntity(user,
                new TrainingTypeEntity(2, TrainingType.YOGA));
        entity.setId(17);

        Trainer response = mapper.toResponse(entity);

        assertEquals(17, response.id());
        assertEquals("Maria", response.firstName());
        assertEquals("Green", response.lastName());
        assertEquals("Maria.Green", response.username());
        assertFalse(response.active());
        assertEquals(TrainingType.YOGA, response.specialization());
    }
}

