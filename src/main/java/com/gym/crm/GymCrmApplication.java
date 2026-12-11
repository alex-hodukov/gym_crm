package com.gym.crm;

import com.gym.crm.config.AppConfig;
import com.gym.crm.dto.request.TraineeCreateRequest;
import com.gym.crm.dto.request.TraineeUpdateRequest;
import com.gym.crm.dto.request.TrainerCreateRequest;
import com.gym.crm.dto.request.TrainerUpdateRequest;
import com.gym.crm.dto.request.TrainingCreateRequest;
import com.gym.crm.dto.response.Trainee;
import com.gym.crm.dto.response.Trainer;
import com.gym.crm.dto.response.Training;
import com.gym.crm.entity.TrainingType;
import com.gym.crm.service.TraineeService;
import com.gym.crm.service.TrainerService;
import com.gym.crm.service.TrainingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;

public final class GymCrmApplication {
    private static final Logger log = LoggerFactory.getLogger(GymCrmApplication.class);

    private GymCrmApplication() {
    }

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {

            TraineeService traineeService = context.getBean(TraineeService.class);
            TrainerService trainerService = context.getBean(TrainerService.class);
            TrainingService trainingService = context.getBean(TrainingService.class);

            printSection("INITIAL DATA");
            Trainee existingTrainee = traineeService.selectProfile(1);
            Trainer existingTrainer = trainerService.selectProfile(1);
            Training existingTraining = trainingService.selectTraining(1);

            log.info("Existing trainee: {}", existingTrainee);
            log.info("Existing trainer: {}", existingTrainer);
            log.info("Existing training: {}", existingTraining);

            printSection("CREATE PROFILES");
            Trainee trainee = traineeService.createProfile(new TraineeCreateRequest(
                    "Demo",
                    "Trainee",
                    LocalDate.of(2000, 1, 15),
                    "123 Main Street"));

            Trainer trainer = trainerService.createProfile(new TrainerCreateRequest(
                    "Alex",
                    "Coach",
                    TrainingType.STRENGTH));

            log.info("Created trainee #{} — {} {}", trainee.id(), trainee.firstName(), trainee.lastName());
            log.info("Created trainer #{} — {} {}, specialization: {}",
                    trainer.id(), trainer.firstName(), trainer.lastName(), trainer.specialization());

            printSection("BOOK TRAINING");
            Training training = trainingService.createTraining(new TrainingCreateRequest(
                    trainee.id(),
                    trainer.id(),
                    "Strength fundamentals",
                    TrainingType.STRENGTH,
                    LocalDate.of(2026, 12, 20),
                    75));

            log.info("Booked training #{}: '{}' for trainee #{} with trainer #{}",
                    training.id(), training.name(), training.traineeId(), training.trainerId());

            printSection("UPDATE PROFILES");
            Trainee updatedTrainee = traineeService.updateProfile(
                    trainee.id(),
                    new TraineeUpdateRequest(
                            "Demo",
                            "Athlete",
                            LocalDate.of(2000, 1, 15),
                            "456 New Street",
                            true));

            Trainer updatedTrainer = trainerService.updateProfile(
                    trainer.id(),
                    new TrainerUpdateRequest(
                            "Alex",
                            "Senior-Coach",
                            TrainingType.STRENGTH,
                            true));

            log.info("Updated trainee: {}", updatedTrainee);
            log.info("Updated trainer: {}", updatedTrainer);

            printSection("VERIFY RESULTS");
            log.info("Trainee lookup: {}", traineeService.selectProfile(trainee.id()));
            log.info("Trainer lookup: {}", trainerService.selectProfile(trainer.id()));
            log.info("Training lookup: {}", trainingService.selectTraining(training.id()));

            printSection("CLEANUP");
            traineeService.deleteProfile(trainee.id());
            log.info("Deleted demo trainee #{} and its linked training sessions", trainee.id());
            log.info("Demo workflow completed successfully");
        }
    }

    private static void printSection(String title) {
        log.info("\n========== {} ==========", title);
    }
}
