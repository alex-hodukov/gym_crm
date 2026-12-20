package com.gym.crm.service;

import com.gym.crm.dto.request.Credentials;
import com.gym.crm.dto.request.TraineeCreateRequest;
import com.gym.crm.dto.request.TraineeUpdateRequest;
import com.gym.crm.dto.response.Trainee;
import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.entity.UserEntity;
import com.gym.crm.exception.TraineeNotFoundException;
import com.gym.crm.mapper.TraineeMapper;
import com.gym.crm.repository.TraineeRepository;
import com.gym.crm.repository.TrainingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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

    @InjectMocks
    private TraineeService service;

    @Test
    void createProfile_shouldGenerateCredentialsAndSaveTraineeAndReturnProfile_whenRequestIsValid() {
        TraineeCreateRequest request = new TraineeCreateRequest(
                "John", "Smith", LocalDate.of(1995, 3, 12), "Main Street 10");
        TraineeEntity trainee = new TraineeEntity();
        TraineeEntity saved = new TraineeEntity();
        saved.setId(1);
        Trainee response = new Trainee(1, "John", "Smith", "John.Smith",request.dateOfBirth(), request.address());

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
        verifyNoInteractions(trainingRepository);
    }

    @Test
    void updateProfile_shouldSaveMappedEntityAndReturnUpdatedProfile_whenTraineeExists() {
        TraineeUpdateRequest request = new TraineeUpdateRequest(
                "John", "Smith", LocalDate.of(1995, 3, 12), "New Address");
        UserEntity user = new UserEntity("Old", "Name", "John.Smith", "password10", false);
        TraineeEntity existing = new TraineeEntity(user,
                LocalDate.of(1990, 1, 1), "Old Address");
        existing.setId(2);
        TraineeEntity mappedUpdated = new TraineeEntity(
                new UserEntity(7, "John", "Smith", "John.Smith", "password10", false),
                request.dateOfBirth(), request.address());
        mappedUpdated.setId(2);

        Trainee response = new Trainee(2, "John", "Smith", "John.Smith",
                request.dateOfBirth(), request.address());

        when(traineeRepository.findById(2)).thenReturn(Optional.of(existing));
        when(traineeMapper.updateEntity(request, existing)).thenReturn(mappedUpdated);
        when(traineeRepository.save(mappedUpdated)).thenReturn(mappedUpdated);
        when(traineeMapper.toResponse(mappedUpdated)).thenReturn(response);

        Trainee updated = service.updateProfile(2, request);

        assertEquals("John.Smith", updated.username());
        verify(traineeRepository).findById(2);
        verify(traineeMapper).updateEntity(request, existing);
        verify(traineeRepository).save(mappedUpdated);
        verify(traineeMapper).toResponse(mappedUpdated);
        verifyNoMoreInteractions(traineeRepository, traineeMapper);
        verifyNoInteractions(credentialService, trainingRepository);
    }

    @Test
    void updateProfile_shouldThrowTraineeNotFoundException_whenTraineeDoesNotExist() {
        TraineeUpdateRequest request = new TraineeUpdateRequest(
                "John", "Smith", LocalDate.of(1995, 3, 12), "Address");

        when(traineeRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(TraineeNotFoundException.class, () -> service.updateProfile(99, request));

        verify(traineeRepository).findById(99);
        verifyNoMoreInteractions(traineeRepository);
        verifyNoInteractions(credentialService, traineeMapper, trainingRepository);
    }

    @Test
    void deleteProfile_shouldDeleteTraineeAndLinkedTrainings_whenTraineeExists() {
        TraineeEntity trainee = new TraineeEntity(new UserEntity("John", "Smith", "John.Smith", "password", true),
                LocalDate.of(1995, 3, 12), "Address");
        trainee.setId(3);

        when(traineeRepository.findByUsernameIgnoreCase("John.Smith"))
                .thenReturn(Optional.of(trainee));

        service.deleteProfile("John.Smith");

        verify(traineeRepository).findByUsernameIgnoreCase("John.Smith");
        verify(trainingRepository).deleteByTraineeId(3);
        verify(traineeRepository).deleteByUsernameIgnoreCase("John.Smith");
        verifyNoMoreInteractions(traineeRepository, trainingRepository);
        verifyNoInteractions(credentialService, traineeMapper);
    }

    @Test
    void deleteProfile_shouldThrowTraineeNotFoundException_whenTraineeDoesNotExist() {
        when(traineeRepository.findByUsernameIgnoreCase("Missing.User")).thenReturn(Optional.empty());

        assertThrows(TraineeNotFoundException.class, () -> service.deleteProfile("Missing.User"));

        verify(traineeRepository).findByUsernameIgnoreCase("Missing.User");
        verifyNoMoreInteractions(traineeRepository);
        verifyNoInteractions(trainingRepository, credentialService, traineeMapper);
    }

    @Test
    void selectProfile_shouldReturnTrainee_whenUsernameExists() {
        TraineeEntity trainee = new TraineeEntity();
        Trainee response = new Trainee(5, "John", "Smith", "John.Smith",
                LocalDate.of(1995, 3, 12), "Address");

        when(traineeRepository.findByUsernameIgnoreCase("John.Smith"))
                .thenReturn(Optional.of(trainee));
        when(traineeMapper.toResponse(trainee))
                .thenReturn(response);

        assertEquals(response, service.selectProfile("John.Smith"));

        verify(traineeRepository).findByUsernameIgnoreCase("John.Smith");
        verify(traineeMapper).toResponse(trainee);
        verifyNoMoreInteractions(traineeRepository, traineeMapper);
        verifyNoInteractions(trainingRepository, credentialService);
    }
}

