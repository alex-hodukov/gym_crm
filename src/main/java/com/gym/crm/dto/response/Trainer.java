package com.gym.crm.dto.response;

import com.gym.crm.entity.TrainingType;

public record Trainer(long id,
                      String firstName,
                      String lastName,
                      String username,
                      boolean active,
                      TrainingType specialization) {
}

