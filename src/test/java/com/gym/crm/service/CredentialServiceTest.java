package com.gym.crm.service;

import com.gym.crm.dto.request.Credentials;
import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.repository.TraineeRepository;
import com.gym.crm.repository.TrainerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class CredentialServiceTest {

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    private CredentialService service;

    @BeforeEach
    void setUp() {
        service = new CredentialService();
        service.setTraineeRepository(traineeRepository);
        service.setTrainerRepository(trainerRepository);
    }

    @Test
    void generate_shouldReturnBaseUsernameAndTenCharacterPassword_whenBaseUsernameIsAvailable() {
        when(traineeRepository.findByUsernameIgnoreCase("John.Smith"))
                .thenReturn(Optional.empty());
        when(trainerRepository.findByUsernameIgnoreCase("John.Smith"))
                .thenReturn(Optional.empty());

        Credentials credentials = service.generate("John", "Smith");

        assertEquals("John.Smith", credentials.username());
        assertEquals(10, credentials.password().length());
        verify(traineeRepository).findByUsernameIgnoreCase("John.Smith");
        verify(trainerRepository).findByUsernameIgnoreCase("John.Smith");
        verifyNoMoreInteractions(traineeRepository, trainerRepository);
    }

    @Test
    void generate_shouldAppendNumericSuffix_whenBaseUsernameAlreadyExists() {
        when(traineeRepository.findByUsernameIgnoreCase("John.Smith"))
                .thenReturn(Optional.of(new TraineeEntity()));
        when(traineeRepository.findByUsernameIgnoreCase("John.Smith1"))
                .thenReturn(Optional.empty());
        when(trainerRepository.findByUsernameIgnoreCase("John.Smith1"))
                .thenReturn(Optional.empty());

        Credentials credentials = service.generate("John", "Smith");

        assertEquals("John.Smith1", credentials.username());
        verify(traineeRepository).findByUsernameIgnoreCase("John.Smith");
        verify(traineeRepository).findByUsernameIgnoreCase("John.Smith1");
        verify(trainerRepository).findByUsernameIgnoreCase("John.Smith1");
        verifyNoMoreInteractions(traineeRepository, trainerRepository);
    }

    @Test
    void generate_shouldUseOnlyAllowedCharactersInPassword_whenUsernameIsAvailable() {
        when(traineeRepository.findByUsernameIgnoreCase("John.Smith"))
                .thenReturn(Optional.empty());
        when(trainerRepository.findByUsernameIgnoreCase("John.Smith"))
                .thenReturn(Optional.empty());

        Credentials credentials = service.generate("John", "Smith");

        assertTrue(credentials.password().chars()
                .allMatch(character -> "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
                        .indexOf(character) >= 0));
        verify(traineeRepository).findByUsernameIgnoreCase("John.Smith");
        verify(trainerRepository).findByUsernameIgnoreCase("John.Smith");
        verifyNoMoreInteractions(traineeRepository, trainerRepository);
    }

}
