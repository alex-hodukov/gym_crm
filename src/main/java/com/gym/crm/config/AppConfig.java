package com.gym.crm.config;

import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.TrainingEntity;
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
        return new ConcurrentHashMap<>();
    }

}
