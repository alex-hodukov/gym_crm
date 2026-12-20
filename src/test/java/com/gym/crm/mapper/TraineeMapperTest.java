package com.gym.crm.mapper;

import com.gym.crm.dto.request.TraineeCreateRequest;
import com.gym.crm.dto.request.TraineeUpdateRequest;
import com.gym.crm.dto.response.Trainee;
import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.entity.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TraineeMapperTest {

    private TraineeMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new TraineeMapper();
    }

    @Test
    void toEntity_shouldMapAllFieldsCorrectly() {
        LocalDate dateOfBirth = LocalDate.of(2000, 5, 10);
        UserEntity user = new UserEntity("John", "Smith", "John.Smith", "password", true);
        user.setId(9);
        TraineeCreateRequest request = new TraineeCreateRequest("John", "Smith", dateOfBirth, "London");

        TraineeEntity entity = mapper.toEntity(request, user);

        assertSame(user, entity.getUser());
        assertEquals(0L, entity.getId());
        assertEquals(9L, entity.getUser().getId());
        assertEquals("John", entity.getUser().getFirstName());
        assertEquals("Smith", entity.getUser().getLastName());
        assertEquals("John.Smith", entity.getUser().getUsername());
        assertEquals("password", entity.getUser().getPassword());
        assertTrue(entity.getUser().isActive());
        assertEquals(dateOfBirth, entity.getDateOfBirth());
        assertEquals("London", entity.getAddress());
    }

    @Test
    void updateEntity_shouldReturnNewInstanceAndNotMutateOriginal() {
        UserEntity existingUser = new UserEntity("Old", "Name", "John.Smith", "password", false);
        existingUser.setId(7);
        LocalDate existingDate = LocalDate.of(1990, 1, 1);
        TraineeEntity entity = new TraineeEntity(existingUser, existingDate, "Old address");
        entity.setId(42);
        LocalDate updatedDate = LocalDate.of(2001, 12, 20);
        TraineeUpdateRequest request = new TraineeUpdateRequest("John", "Smith", updatedDate, "New address");

        TraineeEntity updated = mapper.updateEntity(request, entity);

        assertNotSame(entity, updated);
        assertNotSame(existingUser, updated.getUser());
        assertEquals(42L, updated.getId());
        assertEquals(7L, updated.getUser().getId());
        assertEquals("John", updated.getUser().getFirstName());
        assertEquals("Smith", updated.getUser().getLastName());
        assertEquals("John.Smith", updated.getUser().getUsername());
        assertEquals("password", updated.getUser().getPassword());
        assertFalse(updated.getUser().isActive());
        assertEquals(updatedDate, updated.getDateOfBirth());
        assertEquals("New address", updated.getAddress());

        assertEquals("Old", entity.getUser().getFirstName());
        assertEquals("Name", entity.getUser().getLastName());
        assertEquals(7L, entity.getUser().getId());
        assertEquals("John.Smith", entity.getUser().getUsername());
        assertEquals("password", entity.getUser().getPassword());
        assertFalse(entity.getUser().isActive());
        assertEquals(42L, entity.getId());
        assertEquals(existingDate, entity.getDateOfBirth());
        assertEquals("Old address", entity.getAddress());
    }

    @Test
    void toResponse_shouldMapAllFieldsCorrectly() {
        UserEntity user = new UserEntity("Jane", "Doe", "Jane.Doe", "secret", false);
        LocalDate dateOfBirth = LocalDate.of(1995, 3, 15);
        TraineeEntity entity = new TraineeEntity(user, dateOfBirth, "Paris");
        entity.setId(42);

        Trainee response = mapper.toResponse(entity);

        assertEquals(42, response.id());
        assertEquals("Jane", response.firstName());
        assertEquals("Doe", response.lastName());
        assertEquals("Jane.Doe", response.username());
        assertEquals(dateOfBirth, response.dateOfBirth());
        assertEquals("Paris", response.address());
    }
}

