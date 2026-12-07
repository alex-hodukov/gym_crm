package com.gym.crm.service;

import com.gym.crm.domain.Credentials;
import com.gym.crm.exception.InvalidUsernameException;
import com.gym.crm.repository.TraineeRepository;
import com.gym.crm.repository.TrainerRepository;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class CredentialService {
    private static final int PASSWORD_LENGTH = 10;
    private static final String PASSWORD_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final SecureRandom random = new SecureRandom();
    private final ConcurrentMap<String, Boolean> reservedUsernames = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, AtomicLong> suffixCounters = new ConcurrentHashMap<>();

    public CredentialService(TraineeRepository traineeRepository, TrainerRepository trainerRepository) {
        this.traineeRepository = traineeRepository;
        this.trainerRepository = trainerRepository;
    }

    public Credentials generate(String firstName, String lastName) {
        validateName(firstName, "firstName");
        validateName(lastName, "lastName");

        String requestedUsername = firstName.trim() + "." + lastName.trim();
        String username = reserveUniqueUsername(requestedUsername);
        return new Credentials(username, generatePassword());
    }

    private String reserveUniqueUsername(String username) {
        String normalized = username.toLowerCase(Locale.ROOT);
        AtomicLong suffixCounter = suffixCounters.computeIfAbsent(normalized, ignored -> new AtomicLong());

        while (true) {
            long suffix = suffixCounter.getAndIncrement();
            String candidate = suffix == 0 ? username : username + suffix;
            String normalizedCandidate = candidate.toLowerCase(Locale.ROOT);

            if (reservedUsernames.putIfAbsent(normalizedCandidate, Boolean.TRUE) != null) {
                continue;
            }

            boolean exists = traineeRepository.findByUsernameIgnoreCase(candidate).isPresent()
                    || trainerRepository.findByUsernameIgnoreCase(candidate).isPresent();

            if (exists) {
                reservedUsernames.remove(normalizedCandidate);
                continue;
            }

            return candidate;
        }
    }

    private String generatePassword() {
        return random.ints(PASSWORD_LENGTH, 0, PASSWORD_CHARACTERS.length())
                .mapToObj(PASSWORD_CHARACTERS::charAt)
                .map(Object::toString)
                .collect(Collectors.joining());
    }

    private void validateName(String name, String fieldName) {
        if (name.isBlank()) {
            throw new InvalidUsernameException(fieldName + " must not be blank");
        }
    }
}

