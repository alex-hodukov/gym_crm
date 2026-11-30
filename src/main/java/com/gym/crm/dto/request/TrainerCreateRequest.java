package com.gym.crm.dto.request;

import com.gym.crm.domain.TrainingType;

public record TrainerCreateRequest(String firstName,
                                   String lastName,
                                   TrainingType specialization) {
}

