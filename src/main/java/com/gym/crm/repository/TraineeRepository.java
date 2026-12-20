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

    public Optional<TraineeEntity> findByUsernameIgnoreCase(String username) {
        return storage.values().stream()
                .filter(trainee -> trainee.getUser().getUsername().equalsIgnoreCase(username))
                .findFirst();
    }

    public void deleteByUsernameIgnoreCase(String username) {
        storage.entrySet().removeIf(entry -> entry.getValue().getUser().getUsername().equalsIgnoreCase(username));
    }

    public void restore(TraineeEntity trainee) {
        if (trainee.getId() <= 0 || storage.putIfAbsent(trainee.getId(), trainee) != null) {
            throw new EntityNotStoredException("Trainee", trainee.getId());
        }
        idSequence.accumulateAndGet(trainee.getId(), Math::max);
    }

}
