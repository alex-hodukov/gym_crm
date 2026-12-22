package com.gym.crm.config;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.TrainingEntity;
import com.gym.crm.entity.TrainingType;
import com.gym.crm.entity.TrainingTypeEntity;
import com.gym.crm.entity.UserEntity;
import com.gym.crm.exception.InvalidInitializationDataException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.ToLongFunction;

@Component
public class InitialDataLoader implements BeanPostProcessor {

    private final InitialData initialData;

    public InitialDataLoader(@Value("${gym.initial-data.file}") Resource initialDataResource) {
        this.initialData = read(initialDataResource);
    }

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) {
        switch (beanName) {
            case "traineeStorage" -> fillStorage(bean, initialData.trainees(), TraineeEntity::getId, "Trainee");
            case "trainerStorage" -> fillStorage(bean,
                    initialData.trainers().stream().map(this::toTrainerEntity).toList(), TrainerEntity::getId, "Trainer");
            case "trainingStorage" -> fillStorage(bean,
                    initialData.trainings().stream().map(this::toTrainingEntity).toList(), TrainingEntity::getId, "Training");
            default -> { }
        }
        return bean;
    }

    private static <T> void fillStorage(Object bean, List<T> entities, ToLongFunction<T> idExtractor, String entityType) {
        Map<Long, T> storage = (Map<Long, T>) bean;
        for (T entity : entities) {
            long id = idExtractor.applyAsLong(entity);
            if (id <= 0 || storage.putIfAbsent(id, entity) != null) {
                throw new InvalidInitializationDataException(entityType + " has an invalid or duplicate id: " + id);
            }
        }
    }

    private TrainerEntity toTrainerEntity(TrainerJsonEntity data) {
        TrainerEntity trainer = new TrainerEntity(data.user(), new TrainingTypeEntity(data.specialization()));
        trainer.setId(data.id());

        return trainer;
    }

    private TrainingEntity toTrainingEntity(TrainingJsonEntity data) {
        TrainingEntity training = new TrainingEntity(data.traineeId(), data.trainerId(), data.name(),
                new TrainingTypeEntity(data.trainingType()), data.trainingDate(), data.durationMinutes());
        training.setId(data.id());

        return training;
    }


    private static InitialData read(Resource resource) {
        ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        try (InputStream inputStream = resource.getInputStream()) {
            return objectMapper.readValue(inputStream, InitialData.class);
        } catch (IOException exception) {
            throw new InvalidInitializationDataException(
                    "Unable to read initialization resource: " + resource.getDescription(), exception);
        }
    }

    private record InitialData(List<TraineeEntity> trainees,
                               List<TrainerJsonEntity> trainers,
                               List<TrainingJsonEntity> trainings) {
    }

    private record TrainerJsonEntity(long id, UserEntity user, TrainingType specialization) {
    }

    private record TrainingJsonEntity(long id, long traineeId, long trainerId, String name,
                                      TrainingType trainingType, LocalDate trainingDate, int durationMinutes) {
    }

}
