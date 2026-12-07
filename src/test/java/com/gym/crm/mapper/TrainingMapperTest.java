package com.gym.crm.mapper;

import com.gym.crm.domain.TrainingType;
import com.gym.crm.dto.request.TrainingCreateRequest;
import com.gym.crm.dto.response.Training;
import com.gym.crm.entity.TrainingEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TrainingMapperTest {

    private TrainingMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new TrainingMapper();
    }

    @Test
    void toEntityMapsCreateRequest() {
        LocalDate trainingDate = LocalDate.of(2026, 12, 7);
        TrainingCreateRequest request = new TrainingCreateRequest(
                3, 8, "Morning strength", TrainingType.STRENGTH, trainingDate, 75);

        TrainingEntity entity = mapper.toEntity(request);

        assertEquals(3, entity.getTraineeId());
        assertEquals(8, entity.getTrainerId());
        assertEquals("Morning strength", entity.getName());
        assertEquals(TrainingType.STRENGTH, entity.getTrainingType());
        assertEquals(trainingDate, entity.getTrainingDate());
        assertEquals(75, entity.getDurationMinutes());
    }

    @Test
    void toResponseMapsEntity() {
        LocalDate trainingDate = LocalDate.of(2026, 12, 8);
        TrainingEntity entity = new TrainingEntity(
                5, 12, "Cardio session", TrainingType.CARDIO, trainingDate, 45);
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

