package com.gym.crm.service;

import com.gym.crm.domain.TrainingType;
import com.gym.crm.dto.request.TrainingCreateRequest;
import com.gym.crm.dto.response.Training;
import com.gym.crm.entity.TraineeEntity;
import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.TrainingEntity;
import com.gym.crm.exception.InvalidProfileException;
import com.gym.crm.exception.TraineeNotFoundException;
import com.gym.crm.exception.TrainerNotFoundException;
import com.gym.crm.exception.TrainingNotFoundException;
import com.gym.crm.mapper.TrainingMapper;
import com.gym.crm.repository.TraineeRepository;
import com.gym.crm.repository.TrainerRepository;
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
import static org.mockito.Mockito.verify;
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

    private TrainingService service;

    @BeforeEach
    void setUp() {
        service = new TrainingService(trainingRepository, traineeRepository, trainerRepository, trainingMapper);
    }

    @Test
    void createsTrainingWithExistingProfiles() {
        TrainingCreateRequest request = new TrainingCreateRequest(
                1, 2, "Morning Fitness", TrainingType.FITNESS,
                LocalDate.of(2026, 12, 1), 60);
        TrainingEntity training = new TrainingEntity();
        TrainingEntity saved = new TrainingEntity();
        saved.setId(10);
        Training response = new Training(10, 1, 2, "Morning Fitness",
                TrainingType.FITNESS, request.trainingDate(), 60);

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
        verifyNoMoreInteractions(traineeRepository, trainerRepository,
                trainingRepository, trainingMapper);
    }

    @Test
    void rejectsMissingTrainee() {
        TrainingCreateRequest request = validRequest();
        when(traineeRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(TraineeNotFoundException.class,
                () -> service.createTraining(request));

        verify(traineeRepository).findById(1);
        verifyNoMoreInteractions(traineeRepository);
    }

    @Test
    void rejectsMissingTrainer() {
        TrainingCreateRequest request = validRequest();
        when(traineeRepository.findById(1)).thenReturn(Optional.of(new TraineeEntity()));
        when(trainerRepository.findById(2)).thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class,
                () -> service.createTraining(request));

        verify(traineeRepository).findById(1);
        verify(trainerRepository).findById(2);
        verifyNoMoreInteractions(traineeRepository, trainerRepository);
    }

    @Test
    void rejectsNonPositiveDuration() {
        TrainingCreateRequest request = new TrainingCreateRequest(
                1, 2, "Morning Fitness", TrainingType.FITNESS,
                LocalDate.of(2026, 12, 1), 0);

        assertThrows(InvalidProfileException.class,
                () -> service.createTraining(request));

        verifyNoMoreInteractions(traineeRepository, trainerRepository,
                trainingRepository, trainingMapper);
    }

    @Test
    void rejectsBlankTrainingName() {
        TrainingCreateRequest request = new TrainingCreateRequest(
                1, 2, " ", TrainingType.FITNESS,
                LocalDate.of(2026, 12, 1), 60);

        assertThrows(InvalidProfileException.class,
                () -> service.createTraining(request));

        verifyNoMoreInteractions(traineeRepository, trainerRepository,
                trainingRepository, trainingMapper);
    }

    @Test
    void selectsExistingTraining() {
        TrainingEntity training = new TrainingEntity();
        Training response = new Training(10, 1, 2, "Morning Fitness",
                TrainingType.FITNESS, LocalDate.of(2026, 12, 1), 60);

        when(trainingRepository.findById(10)).thenReturn(Optional.of(training));
        when(trainingMapper.toResponse(training)).thenReturn(response);

        assertEquals(response, service.selectTraining(10));

        verify(trainingRepository).findById(10);
        verify(trainingMapper).toResponse(training);
        verifyNoMoreInteractions(trainingRepository, trainingMapper);
    }

    @Test
    void throwsForMissingTraining() {
        when(trainingRepository.findById(404)).thenReturn(Optional.empty());

        assertThrows(TrainingNotFoundException.class,
                () -> service.selectTraining(404));

        verify(trainingRepository).findById(404);
        verifyNoMoreInteractions(trainingRepository);
    }

    private TrainingCreateRequest validRequest() {
        return new TrainingCreateRequest(
                1, 2, "Morning Fitness", TrainingType.FITNESS,
                LocalDate.of(2026, 12, 1), 60);
    }
}

