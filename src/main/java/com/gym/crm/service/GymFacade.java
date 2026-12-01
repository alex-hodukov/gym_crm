package com.gym.crm.service;

import com.gym.crm.dto.request.TraineeCreateRequest;
import com.gym.crm.dto.request.TraineeUpdateRequest;
import com.gym.crm.dto.request.TrainerCreateRequest;
import com.gym.crm.dto.request.TrainerUpdateRequest;
import com.gym.crm.dto.request.TrainingCreateRequest;
import com.gym.crm.dto.response.Trainee;
import com.gym.crm.dto.response.Trainer;
import com.gym.crm.dto.response.Training;
import org.springframework.stereotype.Component;

@Component
public class GymFacade {
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    public GymFacade(TraineeService traineeService,
                     TrainerService trainerService,
                     TrainingService trainingService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
    }

    public Trainee createTrainee(TraineeCreateRequest request) {
        return traineeService.createProfile(request);
    }

    public Trainee updateTrainee(long id, TraineeUpdateRequest request) {
        return traineeService.updateProfile(id, request);
    }

    public void deleteTrainee(long id) {
        traineeService.deleteProfile(id);
    }

    public Trainee getTrainee(long id) {
        return traineeService.selectProfile(id);
    }

    public Trainer createTrainer(TrainerCreateRequest request) {
        return trainerService.createProfile(request);
    }

    public Trainer updateTrainer(long id, TrainerUpdateRequest request) {
        return trainerService.updateProfile(id, request);
    }

    public Trainer getTrainer(long id) {
        return trainerService.selectProfile(id);
    }

    public Training createTraining(TrainingCreateRequest request) {
        return trainingService.createTraining(request);
    }

    public Training getTraining(long id) {
        return trainingService.selectTraining(id);
    }
}
