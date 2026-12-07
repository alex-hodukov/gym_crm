package com.gym.crm.service;

import com.gym.crm.domain.Credentials;
import com.gym.crm.domain.TrainingType;
import com.gym.crm.dto.request.TrainerCreateRequest;
import com.gym.crm.dto.request.TrainerUpdateRequest;
import com.gym.crm.dto.response.Trainer;
import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.UserEntity;
import com.gym.crm.exception.InvalidProfileException;
import com.gym.crm.exception.TrainerNotFoundException;
import com.gym.crm.mapper.TrainerMapper;
import com.gym.crm.repository.TrainerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerServiceTest {

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private CredentialService credentialService;

    @Mock
    private TrainerMapper trainerMapper;

    private TrainerService service;

    @BeforeEach
    void setUp() {
        service = new TrainerService(trainerRepository, credentialService, trainerMapper);
    }

    @Test
    void createsTrainerProfile() {
        TrainerCreateRequest request = new TrainerCreateRequest(
                "Jane", "Doe", TrainingType.FITNESS);
        TrainerEntity trainer = new TrainerEntity();
        TrainerEntity saved = new TrainerEntity();
        saved.setId(1);
        Trainer response = new Trainer(1, "Jane", "Doe", "Jane.Doe",
                true, TrainingType.FITNESS);

        when(credentialService.generate("Jane", "Doe"))
                .thenReturn(new Credentials("Jane.Doe", "password10"));
        when(trainerMapper.toEntity(any(TrainerCreateRequest.class), any(UserEntity.class)))
                .thenReturn(trainer);
        when(trainerRepository.save(trainer)).thenReturn(saved);
        when(trainerMapper.toResponse(saved)).thenReturn(response);

        Trainer created = service.createProfile(request);

        assertEquals(1, created.id());
        verify(credentialService).generate("Jane", "Doe");
        verify(trainerMapper).toEntity(any(TrainerCreateRequest.class), any(UserEntity.class));
        verify(trainerRepository).save(trainer);
        verify(trainerMapper).toResponse(saved);
        verifyNoMoreInteractions(credentialService, trainerMapper, trainerRepository);
    }

    @Test
    void updatesExistingProfileAndPreservesCredentials() {
        TrainerUpdateRequest request = new TrainerUpdateRequest(
                "Jane", "Doe", TrainingType.YOGA, true);
        UserEntity user = new UserEntity("Old", "Name", "Jane.Doe", "password10", false);
        TrainerEntity existing = new TrainerEntity(user, TrainingType.FITNESS);
        existing.setId(2);
        Trainer response = new Trainer(2, "Jane", "Doe", "Jane.Doe",
                true, TrainingType.YOGA);

        when(trainerRepository.findById(2)).thenReturn(Optional.of(existing));
        when(trainerRepository.save(existing)).thenReturn(existing);
        when(trainerMapper.toResponse(existing)).thenReturn(response);

        Trainer updated = service.updateProfile(2, request);

        assertEquals("Jane.Doe", updated.username());
        verify(trainerRepository).findById(2);
        verify(trainerMapper).updateEntity(request, existing);
        verify(trainerRepository).save(existing);
        verify(trainerMapper).toResponse(existing);
        verifyNoMoreInteractions(trainerRepository, trainerMapper);
        verify(credentialService, never()).generate(any(), any());
    }

    @Test
    void throwsForMissingTrainerOnUpdate() {
        TrainerUpdateRequest request = new TrainerUpdateRequest(
                "Jane", "Doe", TrainingType.YOGA, true);

        when(trainerRepository.findById(404)).thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class,
                () -> service.updateProfile(404, request));

        verify(trainerRepository).findById(404);
        verifyNoMoreInteractions(trainerRepository);
    }

    @Test
    void selectsExistingTrainer() {
        TrainerEntity trainer = new TrainerEntity();
        Trainer response = new Trainer(5, "Jane", "Doe", "Jane.Doe",
                true, TrainingType.FITNESS);

        when(trainerRepository.findById(5)).thenReturn(Optional.of(trainer));
        when(trainerMapper.toResponse(trainer)).thenReturn(response);

        assertEquals(response, service.selectProfile(5));

        verify(trainerRepository).findById(5);
        verify(trainerMapper).toResponse(trainer);
        verifyNoMoreInteractions(trainerRepository, trainerMapper);
    }

    @Test
    void rejectsBlankTrainerName() {
        TrainerCreateRequest request = new TrainerCreateRequest(
                "", "Doe", TrainingType.FITNESS);

        assertThrows(InvalidProfileException.class,
                () -> service.createProfile(request));

        verify(credentialService, never()).generate(any(), any());
        verifyNoMoreInteractions(credentialService);
    }
}

