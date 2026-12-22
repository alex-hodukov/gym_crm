package com.gym.crm.repository;

import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.entity.UserEntity;
import com.gym.crm.exception.EntityNotStoredException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TraineeRepositoryTest {
    private Map<Long, TraineeEntity> storage;
    private TraineeRepository repository;

    @BeforeEach
    void setUp() {
        storage = new ConcurrentHashMap<>();
        repository = new TraineeRepository();
        repository.setStorage(storage);
    }

    @Test
    void save_shouldAssignIdAboveMaximum_whenStorageIsPreloaded() {
        TraineeEntity trainee = new TraineeEntity();
        trainee.setId(10);
        TraineeEntity lowerId = new TraineeEntity();
        lowerId.setId(3);
        storage.put(10L, trainee);
        storage.put(3L, lowerId);
        repository.setStorage(storage);

        TraineeEntity next = repository.save(new TraineeEntity());

        assertSame(trainee, repository.findById(10).orElseThrow());
        assertEquals(11, next.getId());
    }

    @Test
    void save_shouldReplaceStoredTrainee_whenIdAlreadyExists() {
        TraineeEntity existing = repository.save(new TraineeEntity());
        TraineeEntity replacement = new TraineeEntity();
        replacement.setId(existing.getId());

        TraineeEntity saved = repository.save(replacement);

        assertSame(replacement, saved);
        assertSame(replacement, repository.findById(existing.getId()).orElseThrow());
    }

    @Test
    void save_shouldThrowEntityNotStoredException_whenIdDoesNotExist() {
        TraineeEntity trainee = new TraineeEntity();
        trainee.setId(99);

        assertThrows(EntityNotStoredException.class, () -> repository.save(trainee));

        assertEquals(Optional.empty(), repository.findById(99));
    }

    @Test
    void findById_shouldReturnEmpty_whenTraineeDoesNotExist() {
        long missingId = 99L;

        Optional<TraineeEntity> result = repository.findById(missingId);

        assertEquals(Optional.empty(), result);
    }

    @Test
    void findByUsername_shouldReturnEmpty_whenUsernameDoesNotExist() {
        String missingUsername = "Missing.User";

        Optional<TraineeEntity> result = repository.findByUsername(missingUsername);

        assertEquals(Optional.empty(), result);
    }

    @Test
    void deleteByUsername_shouldLeaveStorageUnchanged_whenUsernameDoesNotExist() {
        TraineeEntity trainee = new TraineeEntity();
        trainee.setUser(new UserEntity("John", "Smith", "John.Smith", "password10", true));
        repository.save(trainee);

        repository.deleteByUsername("Missing.User");

        assertSame(trainee, repository.findById(trainee.getId()).orElseThrow());
    }


}

