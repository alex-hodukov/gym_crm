package com.gym.crm.exception;

public class TrainerNotFoundException extends GymCrmException {
    public TrainerNotFoundException(long id) {
        super("Trainer not found: id=" + id);
    }

    public TrainerNotFoundException(String username) {
        super("Trainer not found: username=" + username);
    }
}

