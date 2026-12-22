package com.gym.crm.entity;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class TrainingEntity {

    @EqualsAndHashCode.Exclude
    private long id;

    @EqualsAndHashCode.Exclude
    private long traineeId;

    @EqualsAndHashCode.Exclude
    private long trainerId;

    private String name;
    private TrainingTypeEntity trainingType;
    private LocalDate trainingDate;
    private int durationMinutes;

    public TrainingEntity(long traineeId, long trainerId, String name,
                          TrainingTypeEntity trainingType, LocalDate trainingDate, int durationMinutes) {
        this.traineeId = traineeId;
        this.trainerId = trainerId;
        this.name = name;
        this.trainingType = trainingType;
        this.trainingDate = trainingDate;
        this.durationMinutes = durationMinutes;
    }

}
