package com.gym.crm.service;

import com.gym.crm.dto.request.Credentials;
import com.gym.crm.repository.UsernameRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.stream.Collectors;

@Service
public class CredentialService {
    private static final int PASSWORD_LENGTH = 10;
    private static final String PASSWORD_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private UsernameRepository usernameRepository;
    private final SecureRandom random = new SecureRandom();

    @Autowired
    public void setUsernameRepository(UsernameRepository usernameRepository) { this.usernameRepository = usernameRepository; }

    public Credentials generate(String firstName, String lastName) {
        String requestedUsername = firstName.trim() + "." + lastName.trim();
        String username = usernameRepository.reserveUsername(requestedUsername);

        return new Credentials(username, generatePassword());
    }


    private String generatePassword() {
        return random.ints(PASSWORD_LENGTH, 0, PASSWORD_CHARACTERS.length())
                .mapToObj(PASSWORD_CHARACTERS::charAt)
                .map(Object::toString)
                .collect(Collectors.joining());
    }
}

