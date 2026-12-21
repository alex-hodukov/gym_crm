package com.gym.crm.repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class UsernameRepository {

    private final Lock lock = new ReentrantLock();
    private final Path reservedUsernames;

    public UsernameRepository(Path reservedUsernames) {
        try {
            this.reservedUsernames = reservedUsernames.toAbsolutePath().normalize();
            Files.createDirectories(this.reservedUsernames.getParent());

            lock.lock();
            try {
                if (Files.notExists(this.reservedUsernames)) {
                    Files.createFile(this.reservedUsernames);
                }
            } finally {
                lock.unlock();
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to initialize username reservation file", exception);
        }
    }

    public String reserveUsername(String requestedUsername) {
        lock.lock();
        try {
            Set<String> reserved = readReservedUsernames();

            long suffix = 0;
            String candidate = requestedUsername;
            while (!reserved.add(candidate)) {
                candidate = requestedUsername + ++suffix;
            }

            addUsernameToFile(candidate);

            return candidate;
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to reserve username", exception);
        } finally {
            lock.unlock();
        }
    }

    private Set<String> readReservedUsernames() throws IOException {
        return new HashSet<>(Files.readAllLines(reservedUsernames, StandardCharsets.UTF_8));
    }

    private void addUsernameToFile(String username) throws IOException {
        Files.writeString(
                reservedUsernames,
                username + System.lineSeparator(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
    }
}