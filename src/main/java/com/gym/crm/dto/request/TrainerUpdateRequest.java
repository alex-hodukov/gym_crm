package com.gym.crm.dto.request;

import com.gym.crm.entity.TrainingType;

public record TrainerUpdateRequest(String firstName,
                                   String lastName,
                                   TrainingType specialization,
                                   boolean active) {
}

