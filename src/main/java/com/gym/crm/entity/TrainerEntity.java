package com.gym.crm.entity;

import com.gym.crm.domain.TrainingType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
public class TrainerEntity {
    private long id;
    private UserEntity user;
    private TrainingType specialization;

    public TrainerEntity(UserEntity user, TrainingType specialization) {
        this.user = user;
        this.specialization = specialization;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof TrainerEntity that)) {
            return false;
        }
        return id != 0 && id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

