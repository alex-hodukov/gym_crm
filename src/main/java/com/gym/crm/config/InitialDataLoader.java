package com.gym.crm.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.TrainingEntity;
import com.gym.crm.entity.TrainingType;
import com.gym.crm.exception.InvalidInitializationDataException;
import com.gym.crm.repository.TraineeRepository;
import com.gym.crm.repository.TrainerRepository;
import com.gym.crm.repository.TrainingRepository;
import com.gym.crm.service.TrainingTypeService;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Component
public class  InitialDataLoader implements InitializingBean {
    private final Resource initialDataResource;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final TrainingRepository trainingRepository;
    private final Map<Long, TraineeEntity> traineeStorage;
    private final Map<Long, TrainerEntity> trainerStorage;
    private final TrainingTypeService trainingTypeService;
    private final ObjectMapper objectMapper;

    private boolean loaded;

    public InitialDataLoader(@Value("${gym.initial-data.file}") Resource initialDataResource,
                             TraineeRepository traineeRepository,
                             TrainerRepository trainerRepository,
                             TrainingRepository trainingRepository,
                             @Qualifier("traineeStorage") Map<Long, TraineeEntity> traineeStorage,
                             @Qualifier("trainerStorage") Map<Long, TrainerEntity> trainerStorage,
                             TrainingTypeService trainingTypeService) {
        this.initialDataResource = initialDataResource;
        this.traineeRepository = traineeRepository;
        this.trainerRepository = trainerRepository;
        this.trainingRepository = trainingRepository;
        this.traineeStorage = traineeStorage;
        this.trainerStorage = trainerStorage;
        this.trainingTypeService = trainingTypeService;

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
            TrainerEntity trainer = new TrainerEntity();
            trainer.setId(node.path("id").asLong());

            JsonNode userNode = node.get("user");
            if (userNode != null) {
                trainer.setUser(objectMapper.convertValue(userNode, com.gym.crm.entity.UserEntity.class));
            }

            JsonNode specializationNode = node.get("specialization");
            if (specializationNode != null && specializationNode.isTextual()) {
                TrainingType specialization = TrainingType.valueOf(specializationNode.asText());
                trainer.setSpecialization(trainingTypeService.resolve(specialization));
            }

            validateId("trainer", trainer.getId(), ids);
            validateTrainer(trainer);
            trainerRepository.restore(trainer);
        }
    }

    private void loadTrainings(JsonNode root) {
        JsonNode collection = requiredArray(root, "trainings");
        Set<Long> ids = new HashSet<>();

        for (JsonNode node : collection) {
            TrainingEntity training = new TrainingEntity();
            training.setId(node.path("id").asLong());
            training.setTraineeId(node.path("traineeId").asLong());
            training.setTrainerId(node.path("trainerId").asLong());
            training.setName(node.path("name").asText(null));

            JsonNode trainingTypeNode = node.get("trainingType");
            if (trainingTypeNode != null && trainingTypeNode.isTextual()) {
                TrainingType trainingType = TrainingType.valueOf(trainingTypeNode.asText());
                training.setTrainingType(trainingTypeService.resolve(trainingType));
            }

            JsonNode trainingDateNode = node.get("trainingDate");
            if (trainingDateNode != null && trainingDateNode.isTextual()) {
                training.setTrainingDate(java.time.LocalDate.parse(trainingDateNode.asText()));
            }
            training.setDurationMinutes(node.path("durationMinutes").asInt());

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
                || !StringUtils.hasText(trainee.getUser().getFirstName())
                || !StringUtils.hasText(trainee.getUser().getLastName())) {
            throw new InvalidInitializationDataException("Trainee has no valid user profile");
        }

        if (trainee.getDateOfBirth() == null) {
            throw new InvalidInitializationDataException("Trainee has no date of birth: id=" + trainee.getId());
        }
    }

    private void validateTrainer(TrainerEntity trainer) {
        if (trainer.getUser() == null
                || !StringUtils.hasText(trainer.getUser().getFirstName())
                || !StringUtils.hasText(trainer.getUser().getLastName())) {
            throw new InvalidInitializationDataException("Trainer has no valid user profile");
        }

        if (trainer.getSpecialization() == null) {
            throw new InvalidInitializationDataException("Trainer has no specialization: id=" + trainer.getId());
        }
    }

    private void validateTraining(TrainingEntity training) {
        if (!StringUtils.hasText(training.getName())) {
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
