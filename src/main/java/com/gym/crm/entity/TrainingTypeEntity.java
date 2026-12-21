package com.gym.crm.entity;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public class TrainingTypeEntity {

    @EqualsAndHashCode.Exclude
    final private long id;
    final private TrainingType name;

    public TrainingTypeEntity(TrainingType trainingType) {
        this.id = trainingType.ordinal() + 1L;
        this.name = trainingType;
    }

}

