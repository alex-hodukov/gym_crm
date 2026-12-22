package com.gym.crm.config;

import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.TrainingEntity;
import com.gym.crm.entity.TrainingType;
import com.gym.crm.exception.InvalidInitializationDataException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.io.ByteArrayResource;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    private InitialDataLoader loader;

    @BeforeEach
    void setUp() {
        loader = new InitialDataLoader(new ByteArrayResource(INITIAL_DATA.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void shouldStoreTrainee_whenTraineeStorageBeanIsProcessed() {
        Map<Long, TraineeEntity> storage = new ConcurrentHashMap<>();

        Object result = loader.postProcessBeforeInitialization(storage, "traineeStorage");

        assertSame(storage, result);
        TraineeEntity restoredTrainee = storage.get(10L);
        assertEquals(10L, restoredTrainee.getId());
        assertEquals(1L, restoredTrainee.getUser().getId());
        assertEquals("John", restoredTrainee.getUser().getFirstName());
        assertEquals("Smith", restoredTrainee.getUser().getLastName());
        assertEquals("John.Smith", restoredTrainee.getUser().getUsername());
        assertEquals("password", restoredTrainee.getUser().getPassword());
        assertTrue(restoredTrainee.getUser().isActive());
        assertEquals(LocalDate.of(1995, 3, 12), restoredTrainee.getDateOfBirth());
        assertEquals("Main Street", restoredTrainee.getAddress());

    }

    @Test
    void shouldStoreTrainerWithSpecialization_whenTrainerStorageBeanIsProcessed() {
        Map<Long, TrainerEntity> storage = new ConcurrentHashMap<>();

        Object result = loader.postProcessBeforeInitialization(storage, "trainerStorage");

        assertSame(storage, result);
        TrainerEntity restoredTrainer = storage.get(20L);
        assertEquals(20L, restoredTrainer.getId());
        assertEquals(2L, restoredTrainer.getUser().getId());
        assertEquals("Jane", restoredTrainer.getUser().getFirstName());
        assertEquals("Doe", restoredTrainer.getUser().getLastName());
        assertEquals("Jane.Doe", restoredTrainer.getUser().getUsername());
        assertEquals("password", restoredTrainer.getUser().getPassword());
        assertTrue(restoredTrainer.getUser().isActive());
        assertEquals(1L, restoredTrainer.getSpecialization().getId());
        assertEquals(TrainingType.FITNESS, restoredTrainer.getSpecialization().getName());

    }

    @Test
    void shouldStoreTrainingWithType_whenTrainingStorageBeanIsProcessed() {
        Map<Long, TrainingEntity> storage = new ConcurrentHashMap<>();

        Object result = loader.postProcessBeforeInitialization(storage, "trainingStorage");

        assertSame(storage, result);
        TrainingEntity training = storage.get(30L);
        assertEquals(30L, training.getId());
        assertEquals(10L, training.getTraineeId());
        assertEquals(20L, training.getTrainerId());
        assertEquals("Morning Fitness", training.getName());
        assertEquals(1L, training.getTrainingType().getId());
        assertEquals(TrainingType.FITNESS, training.getTrainingType().getName());
        assertEquals(LocalDate.of(2026, 12, 1), training.getTrainingDate());
        assertEquals(60, training.getDurationMinutes());
    }

    @ParameterizedTest
    @ValueSource(strings = {"trainees", "trainers", "trainings"})
    void shouldRejectData_whenIdIsNonPositive(String type) {
        InitialDataLoader invalidLoader = getLoaderByType(type, 0);

        assertThrows(InvalidInitializationDataException.class, () -> processStorage(invalidLoader, type));
    }

    @ParameterizedTest
    @ValueSource(strings = {"trainees", "trainers", "trainings"})
    void shouldRejectData_whenIdIsAlreadyStored(String type) {
        InitialDataLoader duplicateLoader = getLoaderByType(type, 1);
        Map<Long, Object> storage = new ConcurrentHashMap<>();
        duplicateLoader.postProcessBeforeInitialization(storage, getBeanName(type));

        assertThrows(InvalidInitializationDataException.class,
                () -> duplicateLoader.postProcessBeforeInitialization(storage, getBeanName(type)));
    }

    @Test
    void shouldLeaveMapUnchanged_whenBeanIsUnrelatedStorage() {
        Map<Long, String> storage = new ConcurrentHashMap<>();
        storage.put(1L, "existing");

        Object result = loader.postProcessBeforeInitialization(storage, "otherStorage");

        assertSame(storage, result);
        assertEquals(Map.of(1L, "existing"), storage);
    }

    @Test
    void shouldRejectDuplicate_whenStorageAlreadyContainsId() {
        TraineeEntity existing = new TraineeEntity();
        Map<Long, TraineeEntity> storage = new ConcurrentHashMap<>();
        storage.put(10L, existing);

        assertThrows(InvalidInitializationDataException.class,
                () -> loader.postProcessBeforeInitialization(storage, "traineeStorage"));

        assertSame(existing, storage.get(10L));
    }

    private static InitialDataLoader getLoaderByType(String type, long id) {
        String typeField = switch (type) {
            case "trainees" -> "";
            case "trainers" -> ",\"specialization\":\"FITNESS\"";
            case "trainings" -> ",\"trainingType\":\"FITNESS\"";
            default -> throw new IllegalArgumentException(type);
        };

        String entry = "{\"id\":" + id + typeField + "}";
        String json = "{\"trainees\":[], \"trainers\":[], \"trainings\":[]}".replace(
                "\"" + type + "\":[]", "\"" + type + "\":[" + entry + "]");

        return new InitialDataLoader(new ByteArrayResource(json.getBytes(StandardCharsets.UTF_8)));
    }

    private static String getBeanName(String type) {
        return switch (type) {
            case "trainees" -> "traineeStorage";
            case "trainers" -> "trainerStorage";
            case "trainings" -> "trainingStorage";
            default -> throw new IllegalArgumentException(type);
        };
    }

    private static void processStorage(InitialDataLoader loader, String type) {
        loader.postProcessBeforeInitialization(new ConcurrentHashMap<>(), getBeanName(type));
    }
}
