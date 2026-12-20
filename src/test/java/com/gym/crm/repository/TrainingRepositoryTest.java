package com.gym.crm.repository;

import com.gym.crm.entity.TrainingEntity;
import com.gym.crm.entity.TrainingType;
import com.gym.crm.entity.TrainingTypeEntity;
import com.gym.crm.exception.EntityNotStoredException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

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
        TrainingEntity training = new TrainingEntity(1, 2, "Morning Fitness",new TrainingTypeEntity(1, TrainingType.FITNESS),
                LocalDate.of(2026, 12, 11), 60);

        TrainingEntity saved = repository.save(training);

        assertEquals(1L, saved.getId());
        assertSame(training, repository.findById(1).orElseThrow());
    }

    @Test
    void deleteByTraineeId_shouldRemoveOnlyMatchingTrainings_whenTraineeHasTrainings() {
        TrainingEntity first = new TrainingEntity(3, 4, "Yoga", new TrainingTypeEntity(2, TrainingType.YOGA),
                LocalDate.of(2026, 12, 12), 45);
        TrainingEntity second = new TrainingEntity();
        second.setTraineeId(3);
        TrainingEntity other = new TrainingEntity();
        other.setTraineeId(5);
        repository.save(first);
        repository.save(second);
        repository.save(other);

        repository.deleteByTraineeId(3);

        assertEquals(Optional.empty(), repository.findById(first.getId()));
        assertEquals(Optional.empty(), repository.findById(second.getId()));
        assertSame(other, repository.findById(other.getId()).orElseThrow());
    }

    @Test
    void deleteByTraineeId_shouldLeaveStorageUnchanged_whenTraineeHasNoTrainings() {
        TrainingEntity training = new TrainingEntity();
        training.setTraineeId(3);
        repository.save(training);

        repository.deleteByTraineeId(99);

        assertSame(training, repository.findById(training.getId()).orElseThrow());
    }

    @Test
    void restore_shouldPreserveTrainingAndAdvanceIdSequence_whenExistingIdIsProvided() {
        TrainingEntity training = new TrainingEntity();
        training.setId(10);

        repository.restore(training);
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

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void restore_shouldThrowEntityNotStoredException_whenIdIsNotPositive(long id) {
        TrainingEntity training = new TrainingEntity();
        training.setId(id);

        assertThrows(EntityNotStoredException.class, () -> repository.restore(training));

        assertEquals(Optional.empty(), repository.findById(id));
    }

    @Test
    void restore_shouldRejectDuplicateIdAndPreserveOriginal_whenIdAlreadyExists() {
        TrainingEntity existing = new TrainingEntity();
        existing.setId(10);
        repository.restore(existing);

        TrainingEntity duplicate = new TrainingEntity();
        duplicate.setId(10);

        assertThrows(EntityNotStoredException.class, () -> repository.restore(duplicate));

        assertSame(existing, repository.findById(10).orElseThrow());
    }

    @Test
    void restore_shouldKeepHighestIdForSequence_whenIdsAreRestoredOutOfOrder() {
        TrainingEntity higherId = new TrainingEntity();
        higherId.setId(10);
        repository.restore(higherId);
        TrainingEntity lowerId = new TrainingEntity();
        lowerId.setId(3);

        repository.restore(lowerId);
        TrainingEntity next = repository.save(new TrainingEntity());

        assertEquals(11L, next.getId());
    }
}

