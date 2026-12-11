package com.gym.crm.repository;

import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.TrainingType;
import com.gym.crm.entity.TrainingTypeEntity;
import com.gym.crm.entity.UserEntity;
import com.gym.crm.exception.EntityNotStoredException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
    void savesAndFindsTrainerByIdAndUsername() {
        TrainerEntity trainer = new TrainerEntity(
                new UserEntity("Jane", "Doe", "Jane.Doe", "password10", true),
                new TrainingTypeEntity(1, TrainingType.FITNESS));

        TrainerEntity saved = repository.save(trainer);

        assertEquals(1, saved.getId());
        assertTrue(repository.findById(1).isPresent());
        assertTrue(repository.findByUsernameIgnoreCase("jane.doe").isPresent());
    }

    @Test
    void restoresInitialDataAndAdvancesSequence() {
        TrainerEntity trainer = new TrainerEntity();
        trainer.setId(8);

        repository.restore(trainer);
        TrainerEntity next = repository.save(new TrainerEntity());

        assertTrue(repository.findById(8).isPresent());
        assertEquals(9, next.getId());
    }

    @Test
    void rejectsDuplicateRestoreAndUnknownUpdate() {
        TrainerEntity restored = new TrainerEntity();
        restored.setId(8);
        repository.restore(restored);

        TrainerEntity duplicate = new TrainerEntity();
        duplicate.setId(8);
        assertThrows(EntityNotStoredException.class, () -> repository.restore(duplicate));

        TrainerEntity unknown = new TrainerEntity();
        unknown.setId(99);
        assertThrows(EntityNotStoredException.class, () -> repository.save(unknown));
    }
}

