package com.gym.crm.entity;

import com.gym.crm.domain.TrainingType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
public class TrainingEntity {
    private long id;
    private long traineeId;
    private long trainerId;
    private String name;
    private TrainingType trainingType;
    private LocalDate trainingDate;
    private int durationMinutes;

    public TrainingEntity(long traineeId, long trainerId, String name,
                          TrainingType trainingType, LocalDate trainingDate, int durationMinutes) {
        this.traineeId = traineeId;
        this.trainerId = trainerId;
        this.name = name;
        this.trainingType = trainingType;
        this.trainingDate = trainingDate;
        this.durationMinutes = durationMinutes;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof TrainingEntity that)) {
            return false;
        }
        return id != 0 && id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

