package com.gym.crm.repository;

import com.gym.crm.entity.TraineeEntity;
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
    void save_shouldPersist_whenUsernameDiffersInCase() {
        TraineeEntity trainee = new TraineeEntity();
        trainee.setUser(new UserEntity("John", "Smith", "John.Smith", "password10", true));

        TraineeEntity saved = repository.save(trainee);

        assertEquals(1, saved.getId());
        assertTrue(repository.findById(1).isPresent());
        assertTrue(repository.findByUsernameIgnoreCase("john.smith").isPresent());
    }

    @Test
    void restore_shouldPreserveTraineeAndAdvanceIdSequence_whenExistingIdIsProvided() {
        TraineeEntity trainee = new TraineeEntity();
        trainee.setId(5);

        repository.restore(trainee);
        TraineeEntity next = repository.save(new TraineeEntity());

        assertTrue(repository.findById(5).isPresent());
        assertEquals(6, next.getId());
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
    void findByUsernameIgnoreCase_shouldReturnEmpty_whenUsernameDoesNotExist() {
        String missingUsername = "Missing.User";

        Optional<TraineeEntity> result = repository.findByUsernameIgnoreCase(missingUsername);

        assertEquals(Optional.empty(), result);
    }

    @Test
    void deleteByUsernameIgnoreCase_shouldRemoveMatchingTrainee_whenUsernameDiffersInCase() {
        TraineeEntity trainee = new TraineeEntity();
        trainee.setUser(new UserEntity("John", "Smith", "John.Smith", "password10", true));
        repository.save(trainee);

        TraineeEntity other = new TraineeEntity();
        other.setUser(new UserEntity("Jane", "Doe", "Jane.Doe", "password10", true));
        repository.save(other);

        repository.deleteByUsernameIgnoreCase("john.smith");

        assertEquals(Optional.empty(), repository.findById(trainee.getId()));
        assertSame(other, repository.findById(other.getId()).orElseThrow());
    }

    @Test
    void deleteByUsernameIgnoreCase_shouldLeaveStorageUnchanged_whenUsernameDoesNotExist() {
        TraineeEntity trainee = new TraineeEntity();
        trainee.setUser(new UserEntity("John", "Smith", "John.Smith", "password10", true));
        repository.save(trainee);

        repository.deleteByUsernameIgnoreCase("Missing.User");

        assertSame(trainee, repository.findById(trainee.getId()).orElseThrow());
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void restore_shouldThrowEntityNotStoredException_whenIdIsNotPositive(long id) {
        TraineeEntity trainee = new TraineeEntity();
        trainee.setId(id);

        assertThrows(EntityNotStoredException.class, () -> repository.restore(trainee));

        assertEquals(Optional.empty(), repository.findById(id));
    }

    @Test
    void restore_shouldRejectDuplicateIdAndPreserveOriginal_whenIdAlreadyExists() {
        TraineeEntity existing = new TraineeEntity();
        existing.setId(5);
        repository.restore(existing);
        TraineeEntity duplicate = new TraineeEntity();
        duplicate.setId(5);

        assertThrows(EntityNotStoredException.class, () -> repository.restore(duplicate));

        assertSame(existing, repository.findById(5).orElseThrow());
    }

    @Test
    void restore_shouldKeepHighestIdForSequence_whenIdsAreRestoredOutOfOrder() {
        TraineeEntity higherId = new TraineeEntity();
        higherId.setId(10);
        repository.restore(higherId);
        TraineeEntity lowerId = new TraineeEntity();
        lowerId.setId(3);

        repository.restore(lowerId);
        TraineeEntity next = repository.save(new TraineeEntity());

        assertEquals(11L, next.getId());
    }

}

