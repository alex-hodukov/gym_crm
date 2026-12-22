package com.gym.crm.dto.response;

import com.gym.crm.entity.TrainingType;

import java.time.LocalDate;

public record Training(long id,
                       long traineeId,
                       long trainerId,
                       String name,
                       TrainingType trainingType,
                       LocalDate trainingDate,
                       int durationMinutes) {
}

