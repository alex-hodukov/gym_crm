package com.gym.crm.service;

import com.gym.crm.domain.Credentials;
import com.gym.crm.dto.request.TraineeCreateRequest;
import com.gym.crm.dto.request.TraineeUpdateRequest;
import com.gym.crm.dto.response.Trainee;
import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.entity.UserEntity;
import com.gym.crm.exception.InvalidProfileException;
import com.gym.crm.exception.TraineeNotFoundException;
import com.gym.crm.mapper.TraineeMapper;
import com.gym.crm.repository.TraineeRepository;
import com.gym.crm.repository.TrainingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraineeServiceTest {

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainingRepository trainingRepository;

    @Mock
    private CredentialService credentialService;

    @Mock
    private TraineeMapper traineeMapper;

    private TraineeService service;

    @BeforeEach
    void setUp() {
        service = new TraineeService(traineeRepository, trainingRepository, credentialService, traineeMapper);
    }

    @Test
    void createsTraineeProfile() {
        TraineeCreateRequest request = new TraineeCreateRequest(
                "John", "Smith", LocalDate.of(1995, 3, 12), "Main Street 10");
        TraineeEntity trainee = new TraineeEntity();
        TraineeEntity saved = new TraineeEntity();
        saved.setId(1);
        Trainee response = new Trainee(1, "John", "Smith", "John.Smith",
                true, request.dateOfBirth(), request.address());

        when(credentialService.generate("John", "Smith"))
                .thenReturn(new Credentials("John.Smith", "password10"));
        when(traineeMapper.toEntity(any(TraineeCreateRequest.class), any(UserEntity.class)))
                .thenReturn(trainee);
        when(traineeRepository.save(trainee)).thenReturn(saved);
        when(traineeMapper.toResponse(saved)).thenReturn(response);

        Trainee created = service.createProfile(request);

        assertEquals(1, created.id());
        verify(credentialService).generate("John", "Smith");
        verify(traineeMapper).toEntity(any(TraineeCreateRequest.class), any(UserEntity.class));
        verify(traineeRepository).save(trainee);
        verify(traineeMapper).toResponse(saved);
        verifyNoMoreInteractions(credentialService, traineeMapper, traineeRepository);
    }

    @Test
    void updatesExistingProfileAndPreservesCredentials() {
        TraineeUpdateRequest request = new TraineeUpdateRequest(
                "John", "Smith", LocalDate.of(1995, 3, 12), "New Address", true);
        UserEntity user = new UserEntity("Old", "Name", "John.Smith", "password10", false);
        TraineeEntity existing = new TraineeEntity(user,
                LocalDate.of(1990, 1, 1), "Old Address");
        existing.setId(2);

        Trainee response = new Trainee(2, "John", "Smith", "John.Smith",
                true, request.dateOfBirth(), request.address());

        when(traineeRepository.findById(2)).thenReturn(Optional.of(existing));
        when(traineeRepository.save(existing)).thenReturn(existing);
        when(traineeMapper.toResponse(existing)).thenReturn(response);

        Trainee updated = service.updateProfile(2, request);

        assertEquals("John.Smith", updated.username());
        verify(traineeRepository).findById(2);
        verify(traineeMapper).updateEntity(request, existing);
        verify(traineeRepository).save(existing);
        verify(traineeMapper).toResponse(existing);
        verifyNoMoreInteractions(traineeRepository, traineeMapper);
        verify(credentialService, never()).generate(any(), any());
    }

    @Test
    void throwsForMissingTraineeOnUpdate() {
        TraineeUpdateRequest request = new TraineeUpdateRequest(
                "John", "Smith", LocalDate.of(1995, 3, 12), "Address", true);

        when(traineeRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(TraineeNotFoundException.class,
                () -> service.updateProfile(99, request));

        verify(traineeRepository).findById(99);
        verifyNoMoreInteractions(traineeRepository);
    }

    @Test
    void deletesTraineeAndDependentTrainings() {
        TraineeEntity trainee = new TraineeEntity();
        when(traineeRepository.findById(3)).thenReturn(Optional.of(trainee));

        service.deleteProfile(3);

        verify(traineeRepository).findById(3);
        verify(trainingRepository).deleteByTraineeId(3);
        verify(traineeRepository).deleteById(3);
        verifyNoMoreInteractions(traineeRepository, trainingRepository);
    }

    @Test
    void throwsForMissingTraineeOnDelete() {
        when(traineeRepository.findById(404)).thenReturn(Optional.empty());

        assertThrows(TraineeNotFoundException.class,
                () -> service.deleteProfile(404));

        verify(traineeRepository).findById(404);
        verifyNoMoreInteractions(traineeRepository);
        verify(trainingRepository, never()).deleteByTraineeId(any(Long.class));
    }

    @Test
    void selectsExistingTrainee() {
        TraineeEntity trainee = new TraineeEntity();
        Trainee response = new Trainee(5, "John", "Smith", "John.Smith",
                true, LocalDate.of(1995, 3, 12), "Address");

        when(traineeRepository.findById(5)).thenReturn(Optional.of(trainee));
        when(traineeMapper.toResponse(trainee)).thenReturn(response);

        assertEquals(response, service.selectProfile(5));

        verify(traineeRepository).findById(5);
        verify(traineeMapper).toResponse(trainee);
        verifyNoMoreInteractions(traineeRepository, traineeMapper);
    }

    @Test
    void rejectsBlankTraineeName() {
        TraineeCreateRequest request = new TraineeCreateRequest(
                " ", "Smith", LocalDate.of(1995, 3, 12), "Address");

        assertThrows(InvalidProfileException.class,
                () -> service.createProfile(request));

        verify(credentialService, never()).generate(any(), any());
        verifyNoMoreInteractions(credentialService);
    }
}

