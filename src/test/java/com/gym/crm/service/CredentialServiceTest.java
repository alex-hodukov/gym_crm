package com.gym.crm.service;

import com.gym.crm.domain.Credentials;
import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.exception.InvalidUsernameException;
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
        service = new CredentialService(traineeRepository, trainerRepository);
    }

    @Test
    void generatesBaseUsernameAndTenCharacterPassword() {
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
    void generatesNumericSuffixWhenBaseUsernameExists() {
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
    void rejectsBlankFirstName() {
        assertThrows(InvalidUsernameException.class,
                () -> service.generate(" ", "Smith"));

        verifyNoMoreInteractions(traineeRepository, trainerRepository);
    }

    @Test
    void rejectsBlankLastName() {
        assertThrows(InvalidUsernameException.class,
                () -> service.generate("John", ""));

        verifyNoMoreInteractions(traineeRepository, trainerRepository);
    }

    @Test
    void generatedPasswordContainsOnlyAllowedCharacters() {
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

    @Test
    void generatesUniqueUsernamesWhenCalledConcurrently() throws Exception {
        int threadCount = 20;
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);

        when(traineeRepository.findByUsernameIgnoreCase(anyString()))
                .thenReturn(Optional.empty());
        when(trainerRepository.findByUsernameIgnoreCase(anyString()))
                .thenReturn(Optional.empty());

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<Credentials>> futures = new ArrayList<>();

        try {
            for (int index = 0; index < threadCount; index++) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    if (!start.await(5, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Test start timed out");
                    }
                    return service.generate("John", "Smith");
                }));
            }

            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();

            Set<String> usernames = new HashSet<>();
            for (Future<Credentials> future : futures) {
                Credentials credentials = future.get(5, TimeUnit.SECONDS);
                assertFalse(usernames.contains(credentials.username()));
                usernames.add(credentials.username());
                assertEquals(10, credentials.password().length());
            }

            assertEquals(threadCount, usernames.size());
        } finally {
            executor.shutdownNow();
        }
    }

}
