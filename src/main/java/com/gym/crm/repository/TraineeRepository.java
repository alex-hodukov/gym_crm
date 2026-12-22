package com.gym.crm.repository;

import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.exception.EntityNotStoredException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class TraineeRepository {
    private Map<Long, TraineeEntity> storage;
    private final AtomicLong idSequence = new AtomicLong();

    @Autowired
    public void setStorage(Map<Long, TraineeEntity> traineeStorage) {
        this.storage = traineeStorage;
        idSequence.set(traineeStorage.keySet().stream().mapToLong(Long::longValue).max().orElse(0));
    }

    public TraineeEntity  save(TraineeEntity trainee) {
        if (trainee.getId() == 0) {
            trainee.setId(idSequence.incrementAndGet());
        } else if (!storage.containsKey(trainee.getId())) {
            throw new EntityNotStoredException("Trainee", trainee.getId());
        }

        storage.put(trainee.getId(), trainee);
        return trainee;
    }

    public Optional<TraineeEntity> findById(long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Optional<TraineeEntity> findByUsername(String username) {
        return storage.values().stream()
                .filter(trainee -> trainee.getUser().getUsername().equals(username))
                .findFirst();
    }

    public void deleteByUsername(String username) {
        storage.entrySet().removeIf(entry -> entry.getValue().getUser().getUsername().equals(username));
    }

}
