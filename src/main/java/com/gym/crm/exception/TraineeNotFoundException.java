package com.gym.crm.exception;

public class TraineeNotFoundException extends GymCrmException {
    public TraineeNotFoundException(long id) {
        super("Trainee not found: id=" + id);
    }

    public TraineeNotFoundException(String username) {
        super("Trainee not found: username=" + username);
    }
}

