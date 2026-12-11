package com.gym.crm.dto.request;

import com.gym.crm.entity.TrainingType;

public record TrainerCreateRequest(String firstName,
                                   String lastName,
                                   TrainingType specialization) {
}

