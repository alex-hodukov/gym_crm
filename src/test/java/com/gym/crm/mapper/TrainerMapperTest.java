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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
    void toEntity_shouldMapAllFieldsCorrectly() {
        UserEntity user = new UserEntity("Alex", "Brown", "Alex.Brown", "password", true);
        user.setId(9);
        TrainerCreateRequest request = new TrainerCreateRequest("Alex", "Brown", TrainingType.FITNESS);

        TrainerEntity entity = mapper.toEntity(request, user);

        assertSame(user, entity.getUser());
        assertEquals(0L, entity.getId());
        assertEquals(9L, entity.getUser().getId());
        assertEquals("Alex", entity.getUser().getFirstName());
        assertEquals("Brown", entity.getUser().getLastName());
        assertEquals("Alex.Brown", entity.getUser().getUsername());
        assertEquals("password", entity.getUser().getPassword());
        assertTrue(entity.getUser().isActive());
        assertEquals(1L, entity.getSpecialization().getId());
        assertEquals(TrainingType.FITNESS, entity.getSpecialization().getName());
    }

    @Test
    void updateEntity_shouldReturnNewInstanceAndNotMutateOriginal() {
        UserEntity existingUser = new UserEntity("Old", "Name", "Alex.Brown", "password", false);
        existingUser.setId(8);
        TrainerEntity entity = new TrainerEntity(existingUser, new TrainingTypeEntity(5, TrainingType.CARDIO));
        entity.setId(17);
        TrainerUpdateRequest request = new TrainerUpdateRequest("Alex", "Brown", TrainingType.STRENGTH);

        TrainerEntity updated = mapper.updateEntity(request, entity);

        assertNotSame(entity, updated);
        assertNotSame(existingUser, updated.getUser());
        assertEquals(17L, updated.getId());
        assertEquals(8L, updated.getUser().getId());
        assertEquals("Alex", updated.getUser().getFirstName());
        assertEquals("Brown", updated.getUser().getLastName());
        assertEquals("Alex.Brown", updated.getUser().getUsername());
        assertEquals("password", updated.getUser().getPassword());
        assertFalse(updated.getUser().isActive());
        assertEquals(6L, updated.getSpecialization().getId());
        assertEquals(TrainingType.STRENGTH, updated.getSpecialization().getName());

        assertEquals("Old", entity.getUser().getFirstName());
        assertEquals("Name", entity.getUser().getLastName());
        assertEquals(8L, entity.getUser().getId());
        assertEquals("Alex.Brown", entity.getUser().getUsername());
        assertEquals("password", entity.getUser().getPassword());
        assertFalse(entity.getUser().isActive());
        assertEquals(17L, entity.getId());
        assertEquals(5L, entity.getSpecialization().getId());
        assertEquals(TrainingType.CARDIO, entity.getSpecialization().getName());
    }

    @Test
    void toResponse_shouldMapAllFieldsCorrectly() {
        UserEntity user = new UserEntity("Maria", "Green", "Maria.Green", "secret", false);
        TrainerEntity entity = new TrainerEntity(user,new TrainingTypeEntity(2, TrainingType.YOGA));
        entity.setId(17);

        Trainer response = mapper.toResponse(entity);

        assertEquals(17, response.id());
        assertEquals("Maria", response.firstName());
        assertEquals("Green", response.lastName());
        assertEquals("Maria.Green", response.username());
        assertEquals(TrainingType.YOGA, response.specialization());
    }
}

