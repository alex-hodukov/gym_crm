package com.gym.crm.repository;

import com.gym.crm.entity.TrainingEntity;
import com.gym.crm.entity.TrainingType;
import com.gym.crm.entity.TrainingTypeEntity;
import com.gym.crm.exception.EntityNotStoredException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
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
    void save_shouldAssignIdAndPersistTraining_whenTrainingIsNew() {
        TrainingEntity training = new TrainingEntity(1, 2, "Morning Fitness", new TrainingTypeEntity(TrainingType.FITNESS),
                LocalDate.of(2026, 12, 11), 60);

        TrainingEntity saved = repository.save(training);

        assertEquals(1L, saved.getId());
        assertSame(training, repository.findById(1).orElseThrow());
    }

    @Test
    void save_shouldAssignIdAboveMaximum_whenStorageIsPreloaded() {
        TrainingEntity training = new TrainingEntity();
        training.setId(10);
        TrainingEntity lowerId = new TrainingEntity();
        lowerId.setId(3);
        Map<Long, TrainingEntity> storage = new ConcurrentHashMap<>();
        storage.put(10L, training);
        storage.put(3L, lowerId);
        repository.setStorage(storage);

        TrainingEntity next = repository.save(new TrainingEntity());

        assertSame(training, repository.findById(10).orElseThrow());
        assertEquals(11L, next.getId());
    }

    @Test
    void save_shouldReplaceStoredTraining_whenIdAlreadyExists() {
        TrainingEntity existing = repository.save(new TrainingEntity());
        TrainingEntity replacement = new TrainingEntity();
        replacement.setId(existing.getId());

        TrainingEntity saved = repository.save(replacement);

        assertSame(replacement, saved);
        assertSame(replacement, repository.findById(existing.getId()).orElseThrow());
    }

    @Test
    void save_shouldThrowEntityNotStoredException_whenIdDoesNotExist() {
        TrainingEntity training = new TrainingEntity();
        training.setId(99);

        assertThrows(EntityNotStoredException.class, () -> repository.save(training));

        assertEquals(Optional.empty(), repository.findById(99));
    }

    @Test
    void findById_shouldReturnEmpty_whenTrainingDoesNotExist() {
        long missingId = 99L;

        Optional<TrainingEntity> result = repository.findById(missingId);

        assertEquals(Optional.empty(), result);
    }

}

