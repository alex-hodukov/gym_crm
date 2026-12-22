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
public class TraineeEntity {

    @EqualsAndHashCode.Exclude
    private long id;

    private UserEntity user;
    private LocalDate dateOfBirth;
    private String address;

    public TraineeEntity(UserEntity user, LocalDate dateOfBirth, String address) {
        this.user = user;
        this.dateOfBirth = dateOfBirth;
        this.address = address;
    }

}
