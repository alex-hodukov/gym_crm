package com.gym.crm.dto.request;

import com.gym.crm.entity.TrainingType;

import java.time.LocalDate;

public record TrainingCreateRequest(long traineeId,
                                    long trainerId,
                                    String name,
                                    TrainingType trainingType,
                                    LocalDate trainingDate,
                                    int durationMinutes) {
}

