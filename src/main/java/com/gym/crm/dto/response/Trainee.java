package com.gym.crm.dto.response;

import java.time.LocalDate;

public record Trainee(long id,
                      String firstName,
                      String lastName,
                      String username,
                      boolean active,
                      LocalDate dateOfBirth,
                      String address) {
}

