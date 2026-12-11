package com.gym.crm.repository;

import com.gym.crm.entity.TrainingEntity;
import com.gym.crm.entity.TrainingType;
import com.gym.crm.entity.TrainingTypeEntity;
import com.gym.crm.exception.EntityNotStoredException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TrainingRepositoryTest {
    private TrainingRepository repository;

    @BeforeEach
    void setUp() {
        Map<Long, TrainingEntity> storage = new ConcurrentHashMap<>();
        repository = new TrainingRepository();
        repository.setStorage(storage);
    }

    @Test
    void savesAndFindsTraining() {
        TrainingEntity training = new TrainingEntity(
                1, 2, "Morning Fitness",
                new TrainingTypeEntity(1, TrainingType.FITNESS),
                LocalDate.of(2026, 12, 11), 60);

        TrainingEntity saved = repository.save(training);

        assertEquals(1, saved.getId());
        assertTrue(repository.findById(1).isPresent());
    }

    @Test
    void deletesAllTrainingsByTrainee() {
        TrainingEntity training = new TrainingEntity(
                3, 4, "Yoga",
                new TrainingTypeEntity(2, TrainingType.YOGA),
                LocalDate.of(2026, 12, 12), 45);
        TrainingEntity saved = repository.save(training);

        repository.deleteByTraineeId(3);

        assertFalse(repository.findById(saved.getId()).isPresent());
    }

    @Test
    void restoresInitialDataAndAdvancesSequence() {
        TrainingEntity training = new TrainingEntity();
        training.setId(10);

        repository.restore(training);
        TrainingEntity next = repository.save(new TrainingEntity());

        assertTrue(repository.findById(10).isPresent());
        assertEquals(11, next.getId());
    }

    @Test
    void rejectsDuplicateRestoreAndUnknownUpdate() {
        TrainingEntity restored = new TrainingEntity();
        restored.setId(10);
        repository.restore(restored);

        TrainingEntity duplicate = new TrainingEntity();
        duplicate.setId(10);
        assertThrows(EntityNotStoredException.class, () -> repository.restore(duplicate));

        TrainingEntity unknown = new TrainingEntity();
        unknown.setId(99);
        assertThrows(EntityNotStoredException.class, () -> repository.save(unknown));
    }
}

