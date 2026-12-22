package com.gym.crm.repository;

import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.exception.EntityNotStoredException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TrainerRepositoryTest {
    private TrainerRepository repository;

    @BeforeEach
    void setUp() {
        Map<Long, TrainerEntity> storage = new ConcurrentHashMap<>();
        repository = new TrainerRepository();
        repository.setStorage(storage);
    }

    @Test
    void save_shouldAssignIdAboveMaximum_whenStorageIsPreloaded() {
        TrainerEntity trainer = new TrainerEntity();
        trainer.setId(10);
        TrainerEntity lowerId = new TrainerEntity();
        lowerId.setId(3);
        Map<Long, TrainerEntity> storage = new ConcurrentHashMap<>();
        storage.put(10L, trainer);
        storage.put(3L, lowerId);
        repository.setStorage(storage);

        TrainerEntity next = repository.save(new TrainerEntity());

        assertSame(trainer, repository.findById(10).orElseThrow());
        assertEquals(11, next.getId());
    }

    @Test
    void save_shouldReplaceStoredTrainer_whenIdAlreadyExists() {
        TrainerEntity existing = repository.save(new TrainerEntity());
        TrainerEntity replacement = new TrainerEntity();
        replacement.setId(existing.getId());

        TrainerEntity saved = repository.save(replacement);

        assertSame(replacement, saved);
        assertSame(replacement, repository.findById(existing.getId()).orElseThrow());
    }

    @Test
    void save_shouldThrowEntityNotStoredException_whenIdDoesNotExist() {
        TrainerEntity trainer = new TrainerEntity();
        trainer.setId(99);

        assertThrows(EntityNotStoredException.class, () -> repository.save(trainer));

        assertEquals(Optional.empty(), repository.findById(99));
    }

    @Test
    void findById_shouldReturnEmpty_whenTrainerDoesNotExist() {
        long missingId = 99L;

        Optional<TrainerEntity> result = repository.findById(missingId);

        assertEquals(Optional.empty(), result);
    }

    @Test
    void findByUsername_shouldReturnEmpty_whenUsernameDoesNotExist() {
        String missingUsername = "Missing.User";

        Optional<TrainerEntity> result = repository.findByUsername(missingUsername);

        assertEquals(Optional.empty(), result);
    }


}

