package com.gym.crm.dto.request;

import java.time.LocalDate;

public record TraineeUpdateRequest(String firstName,
                                   String lastName,
                                   LocalDate dateOfBirth,
                                   String address,
                                   boolean active) {
}

