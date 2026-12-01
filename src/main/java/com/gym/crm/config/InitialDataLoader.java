package com.gym.crm.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.TrainingEntity;
import com.gym.crm.exception.InvalidInitializationDataException;
import com.gym.crm.repository.TraineeRepository;
import com.gym.crm.repository.TrainerRepository;
import com.gym.crm.repository.TrainingRepository;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Component
public class InitialDataLoader implements InitializingBean {
    private final Resource initialDataResource;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final TrainingRepository trainingRepository;
    private final Map<Long, TraineeEntity> traineeStorage;
    private final Map<Long, TrainerEntity> trainerStorage;
    private final ObjectMapper objectMapper;

    private boolean loaded;

    public InitialDataLoader(@Value("${gym.initial-data.file}") Resource initialDataResource,
                             TraineeRepository traineeRepository,
                             TrainerRepository trainerRepository,
                             TrainingRepository trainingRepository,
                             @Qualifier("traineeStorage") Map<Long, TraineeEntity> traineeStorage,
                             @Qualifier("trainerStorage") Map<Long, TrainerEntity> trainerStorage) {
        this.initialDataResource = initialDataResource;
        this.traineeRepository = traineeRepository;
        this.trainerRepository = trainerRepository;
        this.trainingRepository = trainingRepository;
        this.traineeStorage = traineeStorage;
        this.trainerStorage = trainerStorage;

        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    public void afterPropertiesSet() {
        loadInitialData();
    }

    public void loadInitialData() {
        if (loaded) {
            return;
        }

        try {
            JsonNode root = objectMapper.readTree(initialDataResource.getInputStream());
            loadTrainees(root);
            loadTrainers(root);
            loadTrainings(root);
            loaded = true;
        } catch (IOException exception) {
            throw new InvalidInitializationDataException(
                    "Unable to read initialization resource: " + initialDataResource.getDescription(), exception);
        } catch (RuntimeException exception) {
            throw new InvalidInitializationDataException(
                    "Invalid initial data in: " + initialDataResource.getDescription(), exception);
        }
    }

    private void loadTrainees(JsonNode root) {
        JsonNode collection = requiredArray(root, "trainees");
        Set<Long> ids = new HashSet<>();

        for (JsonNode node : collection) {
            TraineeEntity trainee = objectMapper.convertValue(node, TraineeEntity.class);
            validateId("trainee", trainee.getId(), ids);
            validateTrainee(trainee);
            traineeRepository.restore(trainee);
        }
    }

    private void loadTrainers(JsonNode root) {
        JsonNode collection = requiredArray(root, "trainers");
        Set<Long> ids = new HashSet<>();

        for (JsonNode node : collection) {
            TrainerEntity trainer = objectMapper.convertValue(node, TrainerEntity.class);
            validateId("trainer", trainer.getId(), ids);
            validateTrainer(trainer);
            trainerRepository.restore(trainer);
        }
    }

    private void loadTrainings(JsonNode root) {
        JsonNode collection = requiredArray(root, "trainings");
        Set<Long> ids = new HashSet<>();

        for (JsonNode node : collection) {
            TrainingEntity training = objectMapper.convertValue(node, TrainingEntity.class);
            validateId("training", training.getId(), ids);
            validateTraining(training);
            trainingRepository.restore(training);
        }
    }

    private JsonNode requiredArray(JsonNode root, String name) {
        if (root == null || !root.isObject()) {
            throw new InvalidInitializationDataException("Invalid initialization JSON root");
        }

        JsonNode collection = root.get(name);
        if (collection == null || !collection.isArray()) {
            throw new InvalidInitializationDataException("Invalid JSON array: " + name);
        }
        return collection;
    }

    private void validateId(String entityName, long id, Set<Long> ids) {
        if (id <= 0 || !ids.add(id)) {
            throw new InvalidInitializationDataException(
                    "Invalid or duplicate " + entityName + " ID: " + id);
        }
    }

    private void validateTrainee(TraineeEntity trainee) {
        if (trainee.getUser() == null
                || trainee.getUser().getFirstName() == null
                || trainee.getUser().getFirstName().isBlank()
                || trainee.getUser().getLastName() == null
                || trainee.getUser().getLastName().isBlank()) {
            throw new InvalidInitializationDataException("Trainee has no valid user profile");
        }

        if (trainee.getDateOfBirth() == null) {
            throw new InvalidInitializationDataException("Trainee has no date of birth: id=" + trainee.getId());
        }
    }

    private void validateTrainer(TrainerEntity trainer) {
        if (trainer.getUser() == null
                || trainer.getUser().getFirstName() == null
                || trainer.getUser().getFirstName().isBlank()
                || trainer.getUser().getLastName() == null
                || trainer.getUser().getLastName().isBlank()) {
            throw new InvalidInitializationDataException("Trainer has no valid user profile");
        }

        if (trainer.getSpecialization() == null) {
            throw new InvalidInitializationDataException("Trainer has no specialization: id=" + trainer.getId());
        }
    }

    private void validateTraining(TrainingEntity training) {
        if (training.getName() == null || training.getName().isBlank()) {
            throw new InvalidInitializationDataException("Training has no name: id=" + training.getId());
        }
        if (training.getTrainingType() == null) {
            throw new InvalidInitializationDataException("Training has no type: id=" + training.getId());
        }
        if (training.getTrainingDate() == null) {
            throw new InvalidInitializationDataException("Training has no date: id=" + training.getId());
        }
        if (training.getDurationMinutes() <= 0) {
            throw new InvalidInitializationDataException("Training duration must be positive: id=" + training.getId());
        }
        if (!traineeStorage.containsKey(training.getTraineeId())) {
            throw new InvalidInitializationDataException(
                    "Training references unknown trainee: id=" + training.getTraineeId());
        }
        if (!trainerStorage.containsKey(training.getTrainerId())) {
            throw new InvalidInitializationDataException(
                    "Training references unknown trainer: id=" + training.getTrainerId());
        }
    }
}

