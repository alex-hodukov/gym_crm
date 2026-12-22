package com.gym.crm.dto.request;

import java.time.LocalDate;

public record TraineeCreateRequest(String firstName,
                                   String lastName,
                                   LocalDate dateOfBirth,
                                   String address) {
}

