package com.gym.crm.mapper;

import com.gym.crm.dto.request.TrainingCreateRequest;
import com.gym.crm.dto.response.Training;
import com.gym.crm.entity.TrainingEntity;
import com.gym.crm.entity.TrainingType;
import com.gym.crm.entity.TrainingTypeEntity;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TrainingMapperTest {

    private final TrainingMapper mapper = new TrainingMapper();

    @Test
    void toEntity_shouldMapAllFields_whenRequestIsValid() {
        LocalDate trainingDate = LocalDate.of(2026, 12, 7);
        TrainingCreateRequest request = new TrainingCreateRequest(3, 8, "Morning strength",
                TrainingType.STRENGTH, trainingDate, 75);

        TrainingEntity entity = mapper.toEntity(request);

        assertEquals(0L, entity.getId());
        assertEquals(3, entity.getTraineeId());
        assertEquals(8, entity.getTrainerId());
        assertEquals("Morning strength", entity.getName());
        assertNotNull(entity.getTrainingType());
        assertEquals(6L, entity.getTrainingType().getId());
        assertEquals(TrainingType.STRENGTH, entity.getTrainingType().getName());
        assertEquals(trainingDate, entity.getTrainingDate());
        assertEquals(75, entity.getDurationMinutes());
    }

    @Test
    void toResponse_shouldMapAllFields_whenTrainingIsValid() {
        LocalDate trainingDate = LocalDate.of(2026, 12, 8);
        TrainingEntity entity = new TrainingEntity(5, 12, "Cardio session",
                new TrainingTypeEntity(TrainingType.CARDIO), trainingDate, 45);
        entity.setId(21);

        Training response = mapper.toResponse(entity);

        assertEquals(21, response.id());
        assertEquals(5, response.traineeId());
        assertEquals(12, response.trainerId());
        assertEquals("Cardio session", response.name());
        assertEquals(TrainingType.CARDIO, response.trainingType());
        assertEquals(trainingDate, response.trainingDate());
        assertEquals(45, response.durationMinutes());
    }
}

