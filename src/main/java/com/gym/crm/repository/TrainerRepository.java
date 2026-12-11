package com.gym.crm.repository;

import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.exception.EntityNotStoredException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class TrainerRepository {
    private Map<Long, TrainerEntity> storage;
    private final AtomicLong idSequence = new AtomicLong();

    @Autowired
    public void setStorage(@Qualifier("trainerStorage") Map<Long, TrainerEntity> trainerStorage) {
        this.storage = trainerStorage;
    }

    public TrainerEntity save(TrainerEntity trainer) {
        if (trainer.getId() == 0) {
            trainer.setId(idSequence.incrementAndGet());
        } else if (!storage.containsKey(trainer.getId())) {
            throw new EntityNotStoredException("Trainer", trainer.getId());
        }

        storage.put(trainer.getId(), trainer);
        return trainer;
    }

    public Optional<TrainerEntity> findById(long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Optional<TrainerEntity> findByUsernameIgnoreCase(String username) {
        return storage.values().stream()
                .filter(trainer -> trainer.getUser().getUsername().equalsIgnoreCase(username))
                .findFirst();
    }

    public void restore(TrainerEntity trainer) {
        if (trainer.getId() <= 0 || storage.putIfAbsent(trainer.getId(), trainer) != null) {
            throw new EntityNotStoredException("Trainer", trainer.getId());
        }
        idSequence.accumulateAndGet(trainer.getId(), Math::max);
    }

}
