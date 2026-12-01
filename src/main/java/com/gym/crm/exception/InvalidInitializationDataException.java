package com.gym.crm.exception;

public class InvalidInitializationDataException extends GymCrmException {
    public InvalidInitializationDataException(String message) {
        super(message);
    }

    public InvalidInitializationDataException(String message, Throwable cause) {
        super(message, cause);
    }
}

