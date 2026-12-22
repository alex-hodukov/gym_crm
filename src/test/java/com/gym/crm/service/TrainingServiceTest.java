package com.gym.crm.service;

import com.gym.crm.entity.TrainingType;
import com.gym.crm.dto.request.TrainingCreateRequest;
import com.gym.crm.dto.response.Training;
import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.TrainingEntity;
import com.gym.crm.exception.TraineeNotFoundException;
import com.gym.crm.exception.TrainerNotFoundException;
import com.gym.crm.exception.TrainingNotFoundException;
import com.gym.crm.mapper.TrainingMapper;
import com.gym.crm.repository.TraineeRepository;
import com.gym.crm.repository.TrainerRepository;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {

    @Mock
    private TrainingRepository trainingRepository;

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TrainingMapper trainingMapper;

    @InjectMocks
    private TrainingService service;

    @Test
    void createTraining_shouldSaveAndReturnTraining_whenTraineeAndTrainerExist() {
        TrainingCreateRequest request = new TrainingCreateRequest(1, 2, "Morning Fitness", TrainingType.FITNESS,
                LocalDate.of(2026, 12, 1), 60);
        TrainingEntity training = new TrainingEntity();
        TrainingEntity saved = new TrainingEntity();
        saved.setId(10);

        Training response = new Training(10, 1, 2, "Morning Fitness", TrainingType.FITNESS,
                request.trainingDate(), 60);

        when(traineeRepository.findById(1)).thenReturn(Optional.of(new TraineeEntity()));
        when(trainerRepository.findById(2)).thenReturn(Optional.of(new TrainerEntity()));
        when(trainingMapper.toEntity(request)).thenReturn(training);
        when(trainingRepository.save(training)).thenReturn(saved);
        when(trainingMapper.toResponse(saved)).thenReturn(response);

        Training created = service.createTraining(request);

        assertEquals(10, created.id());
        verify(traineeRepository).findById(1);
        verify(trainerRepository).findById(2);
        verify(trainingMapper).toEntity(request);
        verify(trainingRepository).save(training);
        verify(trainingMapper).toResponse(saved);

        verifyNoMoreInteractions(traineeRepository, trainerRepository, trainingRepository, trainingMapper);
    }

    @Test
    void createTraining_shouldThrowTraineeNotFoundException_whenTraineeDoesNotExist() {
        TrainingCreateRequest request = new TrainingCreateRequest(1, 2, "Morning Fitness", TrainingType.FITNESS,
                LocalDate.of(2026, 12, 1), 60);
        when(traineeRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(TraineeNotFoundException.class, () -> service.createTraining(request));

        verify(traineeRepository).findById(1);

        verifyNoMoreInteractions(traineeRepository);
        verifyNoInteractions(trainerRepository, trainingRepository, trainingMapper);
    }

    @Test
    void createTraining_shouldThrowTrainerNotFoundException_whenTrainerDoesNotExist() {
        TrainingCreateRequest request = new TrainingCreateRequest(1, 2, "Morning Fitness", TrainingType.FITNESS,
                LocalDate.of(2026, 12, 1), 60);
        when(traineeRepository.findById(1)).thenReturn(Optional.of(new TraineeEntity()));
        when(trainerRepository.findById(2)).thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class, () -> service.createTraining(request));

        verify(traineeRepository).findById(1);
        verify(trainerRepository).findById(2);

        verifyNoMoreInteractions(traineeRepository, trainerRepository);
        verifyNoInteractions(trainingRepository, trainingMapper);
    }

    @Test
    void selectTraining_shouldReturnTraining_whenTrainingExists() {
        TrainingEntity training = new TrainingEntity();
        Training response = new Training(10, 1, 2, "Morning Fitness",
                TrainingType.FITNESS, LocalDate.of(2026, 12, 1), 60);

        when(trainingRepository.findById(10)).thenReturn(Optional.of(training));
        when(trainingMapper.toResponse(training)).thenReturn(response);

        assertEquals(response, service.selectTraining(10));

        verify(trainingRepository).findById(10);
        verify(trainingMapper).toResponse(training);

        verifyNoMoreInteractions(trainingRepository, trainingMapper);
        verifyNoInteractions(traineeRepository, trainerRepository);
    }

    @Test
    void selectTraining_shouldThrowTrainingNotFoundException_whenTrainingDoesNotExist() {
        when(trainingRepository.findById(404)).thenReturn(Optional.empty());

        assertThrows(TrainingNotFoundException.class, () -> service.selectTraining(404));

        verify(trainingRepository).findById(404);

        verifyNoMoreInteractions(trainingRepository);
        verifyNoInteractions(traineeRepository, trainerRepository, trainingMapper);
    }

}

