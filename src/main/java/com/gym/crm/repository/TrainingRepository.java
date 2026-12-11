package com.gym.crm.repository;

import com.gym.crm.entity.TrainingEntity;
import com.gym.crm.exception.EntityNotStoredException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class TrainingRepository {
    private Map<Long, TrainingEntity> storage;
    private final AtomicLong idSequence = new AtomicLong();

    @Autowired
    public void setStorage(@Qualifier("trainingStorage") Map<Long, TrainingEntity> trainingStorage) {
        this.storage = trainingStorage;
    }

    public TrainingEntity save(TrainingEntity training) {
        if (training.getId() == 0) {
            training.setId(idSequence.incrementAndGet());
        } else if (!storage.containsKey(training.getId())) {
            throw new EntityNotStoredException("Training", training.getId());
        }

        storage.put(training.getId(), training);
        return training;
    }

    public Optional<TrainingEntity> findById(long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public void restore(TrainingEntity training) {
        if (training.getId() <= 0 || storage.putIfAbsent(training.getId(), training) != null) {
            throw new EntityNotStoredException("Training", training.getId());
        }
        idSequence.accumulateAndGet(training.getId(), Math::max);
    }

    public void deleteByTraineeId(long traineeId) {
        storage.entrySet().removeIf(entry -> entry.getValue().getTraineeId() == traineeId);
    }
}
