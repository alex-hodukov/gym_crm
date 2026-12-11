package com.gym.crm.config;

import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.TrainingEntity;
import com.gym.crm.entity.TrainingType;
import com.gym.crm.entity.TrainingTypeEntity;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
@ComponentScan("com.gym.crm")
@PropertySource("classpath:application.properties")
public class AppConfig {

    @Bean
    public Map<Long, TraineeEntity> traineeStorage() { return new ConcurrentHashMap<>(); }

    @Bean
    public Map<Long, TrainerEntity> trainerStorage() { return new ConcurrentHashMap<>(); }

    @Bean
    public Map<Long, TrainingEntity> trainingStorage() { return new ConcurrentHashMap<>(); }

    @Bean
    public Map<Long, TrainingTypeEntity> trainingTypeStorage() {
        Map<Long, TrainingTypeEntity> storage = new ConcurrentHashMap<>();

        TrainingType[] types = TrainingType.values();
        for (int i = 0; i < types.length; i++) {
            long id = i + 1L;
            storage.put(id, new TrainingTypeEntity(id, types[i]));
        }

        return storage;
    }
}
