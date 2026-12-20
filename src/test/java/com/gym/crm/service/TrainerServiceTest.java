package com.gym.crm.service;

import com.gym.crm.dto.request.Credentials;
import com.gym.crm.entity.TrainingType;
import com.gym.crm.entity.TrainingTypeEntity;
import com.gym.crm.dto.request.TrainerCreateRequest;
import com.gym.crm.dto.request.TrainerUpdateRequest;
import com.gym.crm.dto.response.Trainer;
import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.UserEntity;
import com.gym.crm.exception.TrainerNotFoundException;
import com.gym.crm.mapper.TrainerMapper;
import com.gym.crm.repository.TrainerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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

    @InjectMocks
    private TrainerService service;

    @Test
    void createProfile_shouldGenerateCredentialsAndSaveTrainerAndReturnProfile_whenRequestIsValid() {
        TrainerCreateRequest request = new TrainerCreateRequest("Jane", "Doe", TrainingType.FITNESS);
        TrainerEntity trainer = new TrainerEntity();
        TrainerEntity saved = new TrainerEntity();
        saved.setId(1);
        Trainer response = new Trainer(1, "Jane", "Doe", "Jane.Doe", TrainingType.FITNESS);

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
    void updateProfile_shouldSaveMappedEntityAndReturnUpdatedProfile_whenTrainerExists() {
        TrainerUpdateRequest request = new TrainerUpdateRequest("Jane", "Doe", TrainingType.YOGA);
        UserEntity user = new UserEntity("Old", "Name", "Jane.Doe", "password10", false);
        TrainerEntity existing = new TrainerEntity(user, new TrainingTypeEntity(1, TrainingType.FITNESS));
        existing.setId(2);

        UserEntity updatedUserEntity = new UserEntity(8, "Jane", "Doe", "Jane.Doe", "password10", false);
        TrainerEntity mappedUpdated = new TrainerEntity(updatedUserEntity, new TrainingTypeEntity(2, TrainingType.YOGA));
        mappedUpdated.setId(2);
        Trainer response = new Trainer(2, "Jane", "Doe", "Jane.Doe", TrainingType.YOGA);

        when(trainerRepository.findById(2)).thenReturn(Optional.of(existing));
        when(trainerMapper.updateEntity(request, existing)).thenReturn(mappedUpdated);
        when(trainerRepository.save(mappedUpdated)).thenReturn(mappedUpdated);
        when(trainerMapper.toResponse(mappedUpdated)).thenReturn(response);

        Trainer updated = service.updateProfile(2, request);

        assertEquals("Jane", updated.firstName());
        assertEquals("Doe", updated.lastName());
        assertEquals(TrainingType.YOGA, updated.specialization());
        verify(trainerRepository).findById(2);
        verify(trainerMapper).updateEntity(request, existing);
        verify(trainerRepository).save(mappedUpdated);
        verify(trainerMapper).toResponse(mappedUpdated);

        verifyNoMoreInteractions(trainerRepository, trainerMapper);
        verifyNoInteractions(credentialService);
    }

    @Test
    void updateProfile_shouldThrowTrainerNotFoundException_whenTrainerDoesNotExist() {
        TrainerUpdateRequest request = new TrainerUpdateRequest("Jane", "Doe", TrainingType.YOGA);

        when(trainerRepository.findById(404)).thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class, () -> service.updateProfile(404, request));

        verify(trainerRepository).findById(404);

        verifyNoMoreInteractions(trainerRepository);
        verifyNoInteractions(credentialService, trainerMapper);
    }

    @Test
    void selectProfile_shouldReturnTrainer_whenUsernameExists() {
        TrainerEntity trainer = new TrainerEntity();
        Trainer response = new Trainer(5, "Jane", "Doe", "Jane.Doe",TrainingType.FITNESS);

        when(trainerRepository.findByUsernameIgnoreCase("Jane.Doe")).thenReturn(Optional.of(trainer));
        when(trainerMapper.toResponse(trainer)).thenReturn(response);

        assertEquals(response, service.selectProfile("Jane.Doe"));

        verify(trainerRepository).findByUsernameIgnoreCase("Jane.Doe");
        verify(trainerMapper).toResponse(trainer);

        verifyNoMoreInteractions(trainerRepository, trainerMapper);
        verifyNoInteractions(credentialService);
    }
}

