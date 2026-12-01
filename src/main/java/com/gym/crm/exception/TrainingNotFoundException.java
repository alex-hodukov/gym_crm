package com.gym.crm.exception;

public class TrainingNotFoundException extends GymCrmException {
    public TrainingNotFoundException(long id) {
        super("Training not found: id=" + id);
    }
}

