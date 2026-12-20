package com.gym.crm.dto.response;

import java.time.LocalDate;

public record Trainee(long id,
                      String firstName,
                      String lastName,
                      String username,
                      LocalDate dateOfBirth,
                      String address) {
}

