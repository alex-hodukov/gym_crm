package com.gym.crm.exception;

public class EntityNotStoredException extends GymCrmException {
    public EntityNotStoredException(String entityType, long id) {
        super(entityType + " update is invalid: entity is not stored: id=" + id);
    }
}

