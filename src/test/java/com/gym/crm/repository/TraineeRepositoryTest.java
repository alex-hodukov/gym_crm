package com.gym.crm.repository;

import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.entity.UserEntity;
import com.gym.crm.exception.EntityNotStoredException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
    void savesFindsAndDeletesTrainee() {
        TraineeEntity trainee = new TraineeEntity();
        trainee.setUser(new UserEntity("John", "Smith", "John.Smith", "password10", true));

        TraineeEntity saved = repository.save(trainee);

        assertEquals(1, saved.getId());
        assertTrue(repository.findById(1).isPresent());
        assertTrue(repository.findByUsernameIgnoreCase("john.smith").isPresent());

        repository.deleteById(1);

        assertFalse(repository.findById(1).isPresent());
    }

    @Test
    void restoresInitialDataAndAdvancesSequence() {
        TraineeEntity trainee = new TraineeEntity();
        trainee.setId(5);

        repository.restore(trainee);
        TraineeEntity next = repository.save(new TraineeEntity());

        assertTrue(repository.findById(5).isPresent());
        assertEquals(6, next.getId());
    }

    @Test
    void rejectsDuplicateRestoreAndUnknownUpdate() {
        TraineeEntity restored = new TraineeEntity();
        restored.setId(5);
        repository.restore(restored);

        TraineeEntity duplicate = new TraineeEntity();
        duplicate.setId(5);
        assertThrows(EntityNotStoredException.class, () -> repository.restore(duplicate));

        TraineeEntity unknown = new TraineeEntity();
        unknown.setId(99);
        assertThrows(EntityNotStoredException.class, () -> repository.save(unknown));
    }
}

