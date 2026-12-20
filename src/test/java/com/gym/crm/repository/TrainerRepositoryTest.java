package com.gym.crm.repository;

import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.TrainingType;
import com.gym.crm.entity.TrainingTypeEntity;
import com.gym.crm.entity.UserEntity;
import com.gym.crm.exception.EntityNotStoredException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrainerRepositoryTest {
    private TrainerRepository repository;

    @BeforeEach
    void setUp() {
        Map<Long, TrainerEntity> storage = new ConcurrentHashMap<>();
        repository = new TrainerRepository();
        repository.setStorage(storage);
    }

    @Test
    void saveAndFind_shouldPersistAndReturnTrainer_whenUsernameDiffersInCase() {
        TrainerEntity trainer = new TrainerEntity(new UserEntity("Jane", "Doe", "Jane.Doe", "password10", true),
                new TrainingTypeEntity(1, TrainingType.FITNESS));

        TrainerEntity saved = repository.save(trainer);

        assertEquals(1, saved.getId());
        assertTrue(repository.findById(1).isPresent());
        assertTrue(repository.findByUsernameIgnoreCase("jane.doe").isPresent());
    }

    @Test
    void restore_shouldPreserveTrainerAndAdvanceIdSequence_whenExistingIdIsProvided() {
        TrainerEntity trainer = new TrainerEntity();
        trainer.setId(8);

        repository.restore(trainer);
        TrainerEntity next = repository.save(new TrainerEntity());

        assertTrue(repository.findById(8).isPresent());
        assertEquals(9, next.getId());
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
    void findByUsernameIgnoreCase_shouldReturnEmpty_whenUsernameDoesNotExist() {
        String missingUsername = "Missing.User";

        Optional<TrainerEntity> result = repository.findByUsernameIgnoreCase(missingUsername);

        assertEquals(Optional.empty(), result);
    }

    @Test
    void deleteByUsernameIgnoreCase_shouldRemoveMatchingTrainer_whenUsernameDiffersInCase() {
        TrainerEntity trainer = new TrainerEntity();
        trainer.setUser(new UserEntity("Jane", "Doe", "Jane.Doe", "password10", true));
        repository.save(trainer);
        TrainerEntity other = new TrainerEntity();
        other.setUser(new UserEntity("John", "Smith", "John.Smith", "password10", true));
        repository.save(other);

        repository.deleteByUsernameIgnoreCase("jane.doe");

        assertEquals(Optional.empty(), repository.findById(trainer.getId()));
        assertSame(other, repository.findById(other.getId()).orElseThrow());
    }

    @Test
    void deleteByUsernameIgnoreCase_shouldLeaveStorageUnchanged_whenUsernameDoesNotExist() {
        TrainerEntity trainer = new TrainerEntity();
        trainer.setUser(new UserEntity("Jane", "Doe", "Jane.Doe", "password10", true));
        repository.save(trainer);

        repository.deleteByUsernameIgnoreCase("Missing.User");

        assertSame(trainer, repository.findById(trainer.getId()).orElseThrow());
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void restore_shouldThrowEntityNotStoredException_whenIdIsNotPositive(long id) {
        TrainerEntity trainer = new TrainerEntity();
        trainer.setId(id);

        assertThrows(EntityNotStoredException.class, () -> repository.restore(trainer));

        assertEquals(Optional.empty(), repository.findById(id));
    }

    @Test
    void restore_shouldRejectDuplicateIdAndPreserveOriginal_whenIdAlreadyExists() {
        TrainerEntity existing = new TrainerEntity();
        existing.setId(8);
        repository.restore(existing);
        TrainerEntity duplicate = new TrainerEntity();
        duplicate.setId(8);

        assertThrows(EntityNotStoredException.class, () -> repository.restore(duplicate));

        assertSame(existing, repository.findById(8).orElseThrow());
    }

    @Test
    void restore_shouldKeepHighestIdForSequence_whenIdsAreRestoredOutOfOrder() {
        TrainerEntity higherId = new TrainerEntity();
        higherId.setId(10);
        repository.restore(higherId);
        TrainerEntity lowerId = new TrainerEntity();
        lowerId.setId(3);

        repository.restore(lowerId);
        TrainerEntity next = repository.save(new TrainerEntity());

        assertEquals(11L, next.getId());
    }

}

