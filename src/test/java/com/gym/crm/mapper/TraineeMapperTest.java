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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TraineeMapperTest {

    private TraineeMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new TraineeMapper();
    }

    @Test
    void toEntityMapsCreateRequestAndUser() {
        LocalDate dateOfBirth = LocalDate.of(2000, 5, 10);
        UserEntity user = new UserEntity("John", "Smith", "John.Smith", "password", true);
        TraineeCreateRequest request = new TraineeCreateRequest("John", "Smith", dateOfBirth, "London");

        TraineeEntity entity = mapper.toEntity(request, user);

        assertSame(user, entity.getUser());
        assertEquals(dateOfBirth, entity.getDateOfBirth());
        assertEquals("London", entity.getAddress());
    }

    @Test
    void updateEntityUpdatesMutableFields() {
        TraineeEntity entity = new TraineeEntity(
                new UserEntity("John", "Smith", "John.Smith", "password", true),
                LocalDate.of(1990, 1, 1),
                "Old address");
        LocalDate updatedDate = LocalDate.of(2001, 12, 20);
        TraineeUpdateRequest request = new TraineeUpdateRequest(
                "Ignored", "Ignored", updatedDate, "New address", false);

        mapper.updateEntity(request, entity);

        assertEquals(updatedDate, entity.getDateOfBirth());
        assertEquals("New address", entity.getAddress());
        assertEquals("John", entity.getUser().getFirstName());
        assertTrue(entity.getUser().isActive());
    }

    @Test
    void toResponseMapsEntityAndUser() {
        UserEntity user = new UserEntity("Jane", "Doe", "Jane.Doe", "secret", false);
        TraineeEntity entity = new TraineeEntity(user,
                LocalDate.of(1995, 3, 15), "Paris");
        entity.setId(42);

        Trainee response = mapper.toResponse(entity);

        assertEquals(42, response.id());
        assertEquals("Jane", response.firstName());
        assertEquals("Doe", response.lastName());
        assertEquals("Jane.Doe", response.username());
        assertEquals(false, response.active());
        assertEquals(LocalDate.of(1995, 3, 15), response.dateOfBirth());
        assertEquals("Paris", response.address());
    }
}

