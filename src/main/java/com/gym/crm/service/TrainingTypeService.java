package com.gym.crm.service;

import com.gym.crm.entity.TrainingType;
import com.gym.crm.entity.TrainingTypeEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class TrainingTypeService {
    private final Map<Long, TrainingTypeEntity> trainingTypeStorage;

    public TrainingTypeService(
            @Qualifier("trainingTypeStorage") Map<Long, TrainingTypeEntity> trainingTypeStorage) {
        this.trainingTypeStorage = trainingTypeStorage;
    }

    public TrainingTypeEntity resolve(TrainingType name) {
        if (name == null) {
            return null;
        }

        return trainingTypeStorage.values().stream()
                .filter(type -> type.getName() == name)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown training type: " + name));
    }
}

