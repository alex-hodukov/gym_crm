package com.gym.crm.config;

import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.TrainingEntity;
import com.gym.crm.entity.TrainingType;
import com.gym.crm.entity.TrainingTypeEntity;
import com.gym.crm.exception.InvalidInitializationDataException;
import com.gym.crm.repository.TraineeRepository;
import com.gym.crm.repository.TrainerRepository;
import com.gym.crm.repository.TrainingRepository;
import com.gym.crm.service.TrainingTypeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InitialDataLoaderTest {
    private static final String INITIAL_DATA = """
            {
              "trainees": [{
                "id": 10,
                "user": {"id": 1, "firstName": "John", "lastName": "Smith",
                         "username": "John.Smith", "password": "password", "active": true},
                "dateOfBirth": "1995-03-12", "address": "Main Street"
              }],
              "trainers": [{
                "id": 20,
                "user": {"id": 2, "firstName": "Jane", "lastName": "Doe",
                         "username": "Jane.Doe", "password": "password", "active": true},
                "specialization": "FITNESS"
              }],
              "trainings": [{
                "id": 30, "traineeId": 10, "trainerId": 20,
                "name": "Morning Fitness", "trainingType": "FITNESS",
                "trainingDate": "2026-12-01", "durationMinutes": 60
              }]
            }
            """;

    @Mock
    private ObjectProvider<TrainingTypeService> typeServiceProvider;
    @Mock
    private TrainingTypeService typeService;
    @Mock
    private TraineeRepository traineeRepository;
    @Mock
    private TrainerRepository trainerRepository;
    @Mock
    private TrainingRepository trainingRepository;

    private InitialDataLoader loader;

    @BeforeEach
    void setUp() {
        loader = new InitialDataLoader(jsonResource(INITIAL_DATA), typeServiceProvider);
    }

    @Test
    void whenTrainingTypeStorageIsInitialized_allEnumValuesAreStoredWithSequentialIds() {
        Map<Long, TrainingTypeEntity> storage = new ConcurrentHashMap<>();

        Object result = loader.postProcessAfterInitialization(storage, "trainingTypeStorage");

        assertSame(storage, result);

        TrainingType[] types = TrainingType.values();
        assertEquals(types.length, storage.size());

        for (int i = 0; i < types.length; i++) {
            long id = i + 1L;
            assertEquals(id, storage.get(id).getId());
            assertEquals(types[i], storage.get(id).getName());
        }

        verifyNoInteractions(
                typeServiceProvider,
                typeService,
                traineeRepository,
                trainerRepository,
                trainingRepository
        );
    }

    @Test
    void whenTraineeRepositoryIsInitialized_jsonTraineeIsRestored() {
        Object result = loader.postProcessAfterInitialization(traineeRepository, "traineeRepository");

        ArgumentCaptor<TraineeEntity> trainee = ArgumentCaptor.forClass(TraineeEntity.class);
        verify(traineeRepository).restore(trainee.capture());
        verifyNoMoreInteractions(traineeRepository);
        assertSame(traineeRepository, result);

        TraineeEntity restoredTrainee = trainee.getValue();
        assertEquals(10L, restoredTrainee.getId());
        assertEquals(1L, restoredTrainee.getUser().getId());
        assertEquals("John", restoredTrainee.getUser().getFirstName());
        assertEquals("Smith", restoredTrainee.getUser().getLastName());
        assertEquals("John.Smith", restoredTrainee.getUser().getUsername());
        assertEquals("password", restoredTrainee.getUser().getPassword());
        assertTrue(restoredTrainee.getUser().isActive());
        assertEquals(LocalDate.of(1995, 3, 12), restoredTrainee.getDateOfBirth());
        assertEquals("Main Street", restoredTrainee.getAddress());

        verifyNoInteractions(
                typeServiceProvider,
                typeService,
                trainerRepository,
                trainingRepository
        );
    }

    @Test
    void whenTrainerRepositoryIsInitialized_trainerIsRestoredWithResolvedSpecialization() {
        TrainingTypeEntity fitness = new TrainingTypeEntity(7L, TrainingType.FITNESS);
        when(typeServiceProvider.getObject()).thenReturn(typeService);
        when(typeService.resolve(TrainingType.FITNESS)).thenReturn(fitness);

        Object result = loader.postProcessAfterInitialization(trainerRepository, "trainerRepository");

        ArgumentCaptor<TrainerEntity> trainer = ArgumentCaptor.forClass(TrainerEntity.class);
        verify(trainerRepository).restore(trainer.capture());
        verifyNoMoreInteractions(trainerRepository);
        verify(typeService).resolve(TrainingType.FITNESS);
        assertSame(trainerRepository, result);

        TrainerEntity restoredTrainer = trainer.getValue();
        assertEquals(20L, restoredTrainer.getId());
        assertEquals(2L, restoredTrainer.getUser().getId());
        assertEquals("Jane", restoredTrainer.getUser().getFirstName());
        assertEquals("Doe", restoredTrainer.getUser().getLastName());
        assertEquals("Jane.Doe", restoredTrainer.getUser().getUsername());
        assertEquals("password", restoredTrainer.getUser().getPassword());
        assertTrue(restoredTrainer.getUser().isActive());
        assertSame(fitness, restoredTrainer.getSpecialization());
        assertEquals(7L, restoredTrainer.getSpecialization().getId());
        assertEquals(TrainingType.FITNESS, restoredTrainer.getSpecialization().getName());

        verifyNoInteractions(traineeRepository, trainingRepository);
    }

    @Test
    void whenTrainingRepositoryIsInitialized_trainingIsRestoredWithResolvedType() {
        TrainingTypeEntity fitness = new TrainingTypeEntity(7L, TrainingType.FITNESS);
        when(typeServiceProvider.getObject()).thenReturn(typeService);
        when(typeService.resolve(TrainingType.FITNESS)).thenReturn(fitness);

        Object result = loader.postProcessAfterInitialization(trainingRepository, "trainingRepository");

        ArgumentCaptor<TrainingEntity> training = ArgumentCaptor.forClass(TrainingEntity.class);
        verify(trainingRepository).restore(training.capture());
        verifyNoMoreInteractions(trainingRepository);
        verify(typeService).resolve(TrainingType.FITNESS);
        assertSame(trainingRepository, result);
        assertEquals(30L, training.getValue().getId());
        assertEquals(10L, training.getValue().getTraineeId());
        assertEquals(20L, training.getValue().getTrainerId());
        assertEquals("Morning Fitness", training.getValue().getName());
        assertSame(fitness, training.getValue().getTrainingType());
        assertEquals(7L, training.getValue().getTrainingType().getId());
        assertEquals(TrainingType.FITNESS, training.getValue().getTrainingType().getName());
        assertEquals(LocalDate.of(2026, 12, 1), training.getValue().getTrainingDate());
        assertEquals(60, training.getValue().getDurationMinutes());

        verifyNoInteractions(traineeRepository, trainerRepository);
    }

    private static ByteArrayResource jsonResource(String json) {
        return new ByteArrayResource(json.getBytes(StandardCharsets.UTF_8));
    }
}
