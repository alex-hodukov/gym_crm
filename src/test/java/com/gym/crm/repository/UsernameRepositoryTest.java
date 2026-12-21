package com.gym.crm.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsernameRepositoryTest {
    @TempDir
    private Path directory;

    @Test
    void creatingObjectTest_shouldCreateReservationFileAndParentDirectories_whenFileDoesNotExist() throws Exception {
        Path reservationFile = directory.resolve("nested/reservations/usernames.txt");

        new UsernameRepository(reservationFile);

        assertTrue(Files.isRegularFile(reservationFile));
        assertEquals("", Files.readString(reservationFile));
    }

    @Test
    void creatingObjectTest_shouldPreserveExistingReservations_whenFileAlreadyExists() throws Exception {
        Path reservationFile = directory.resolve("usernames.txt");
        Files.writeString(reservationFile, "existing.user\n");

        new UsernameRepository(reservationFile);

        assertEquals("existing.user\n", Files.readString(reservationFile));
    }

    @Test
    void reserveUsernameTest_shouldReturnAndPersistRequestedUsername_whenItIsAvailable() throws Exception {
        Path reservationFile = directory.resolve("usernames.txt");
        UsernameRepository repository = new UsernameRepository(reservationFile);

        String result = repository.reserveUsername("John.Smith");

        assertEquals("John.Smith", result);
        assertEquals(List.of("John.Smith"), Files.readAllLines(reservationFile));
    }

    @Test
    void reserveUsernameTest_shouldAppendNextNumericSuffix_whenBaseAndFirstSuffixAreReserved() throws Exception {
        Path reservationFile = directory.resolve("usernames.txt");
        Files.write(reservationFile, List.of("John.Smith", "John.Smith1"));
        UsernameRepository repository = new UsernameRepository(reservationFile);

        String result = repository.reserveUsername("John.Smith");

        assertEquals("John.Smith2", result);
        assertEquals(List.of("John.Smith", "John.Smith1", "John.Smith2"), Files.readAllLines(reservationFile));
    }

    @Test
    void reserveUsernameTest_shouldIncrementSuffixOnRepeatedRequests_whenBaseUsernameIsAlreadyReserved() throws Exception {
        Path reservationFile = directory.resolve("usernames.txt");
        UsernameRepository repository = new UsernameRepository(reservationFile);

        String first = repository.reserveUsername("John.Smith");
        String second = repository.reserveUsername("John.Smith");
        String third = repository.reserveUsername("John.Smith");

        assertEquals(List.of("John.Smith", "John.Smith1", "John.Smith2"), List.of(first, second, third));
        assertEquals(List.of("John.Smith", "John.Smith1", "John.Smith2"), Files.readAllLines(reservationFile));
    }

}

