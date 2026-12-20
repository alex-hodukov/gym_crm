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
import com.gym.crm.repository.TraineeRepository;
import com.gym.crm.repository.TrainerRepository;
import com.gym.crm.repository.TrainingRepository;
import com.gym.crm.service.TrainingTypeService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Component
public class InitialDataLoader implements BeanPostProcessor {

    private final InitialData initialData;
    private final ObjectProvider<TrainingTypeService> trainingTypeService;

    public InitialDataLoader(@Value("${gym.initial-data.file}") Resource initialDataResource,
                             ObjectProvider<TrainingTypeService> trainingTypeService) {
        this.initialData = read(initialDataResource);
        this.trainingTypeService = trainingTypeService;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        if ("trainingTypeStorage".equals(beanName)) {
            initializeTrainingTypes(bean);

            return bean;
        }

        switch (bean) {
            case TraineeRepository repository -> initialData.trainees().forEach(repository::restore);
            case TrainerRepository repository ->
                    initialData.trainers().forEach(trainer -> repository.restore(toTrainerEntity(trainer)));
            case TrainingRepository repository ->
                    initialData.trainings().forEach(training -> repository.restore(toTrainingEntity(training)));
            default -> {
            }
        }

        return bean;
    }

    private void initializeTrainingTypes(Object bean) {
        Map<Long, TrainingTypeEntity> storage = (Map<Long, TrainingTypeEntity>) bean;
        TrainingType[] types = TrainingType.values();
        for (int i = 0; i < types.length; i++) {
            long id = i + 1L;
            storage.put(id, new TrainingTypeEntity(id, types[i]));
        }
    }

    private TrainerEntity toTrainerEntity(TrainerJsonEntity data) {
        TrainerEntity trainer = new TrainerEntity(data.user(), resolveTrainingType(data.specialization()));
        trainer.setId(data.id());

        return trainer;
    }

    private TrainingEntity toTrainingEntity(TrainingJsonEntity data) {
        TrainingEntity training = new TrainingEntity(data.traineeId(), data.trainerId(), data.name(),
                resolveTrainingType(data.trainingType()), data.trainingDate(), data.durationMinutes());
        training.setId(data.id());

        return training;
    }

    private TrainingTypeEntity resolveTrainingType(TrainingType type) {
        return trainingTypeService.getObject().resolve(type);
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
