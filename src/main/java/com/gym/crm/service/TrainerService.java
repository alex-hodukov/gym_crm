package com.gym.crm.service;

import com.gym.crm.domain.Credentials;
import com.gym.crm.dto.request.TrainerCreateRequest;
import com.gym.crm.dto.request.TrainerUpdateRequest;
import com.gym.crm.dto.response.Trainer;
import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.UserEntity;
import com.gym.crm.exception.InvalidProfileException;
import com.gym.crm.exception.TrainerNotFoundException;
import com.gym.crm.mapper.TrainerMapper;
import com.gym.crm.repository.TrainerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TrainerService {
    private static final Logger log = LoggerFactory.getLogger(TrainerService.class);

    private final TrainerRepository trainerRepository;
    private final CredentialService credentialService;
    private final TrainerMapper trainerMapper;

    public TrainerService(TrainerRepository trainerRepository,
                          CredentialService credentialService,
                          TrainerMapper trainerMapper) {
        this.trainerRepository = trainerRepository;
        this.credentialService = credentialService;
        this.trainerMapper = trainerMapper;
    }

    public Trainer createProfile(TrainerCreateRequest request) {
        validateCreate(request);
        Credentials credentials = credentialService.generate(request.firstName(), request.lastName());

        UserEntity user = new UserEntity(request.firstName().trim(), request.lastName().trim(),
                credentials.username(), credentials.password(), true);
        TrainerEntity trainer = trainerMapper.toEntity(request, user);
        TrainerEntity created = trainerRepository.save(trainer);

        log.info("Created trainer profile id={}", created.getId());
        return trainerMapper.toResponse(created);
    }

    public Trainer updateProfile(long id, TrainerUpdateRequest request) {
        validateUpdate(request);
        TrainerEntity trainer = trainerRepository.findById(id)
                .orElseThrow(() -> new TrainerNotFoundException(id));

        trainerMapper.updateEntity(request, trainer);
        TrainerEntity updated = trainerRepository.save(trainer);
        log.info("Updated trainer profile id={}", id);
        return trainerMapper.toResponse(updated);
    }

    public Trainer selectProfile(long id) {
        return trainerRepository.findById(id)
                .map(trainerMapper::toResponse)
                .orElseThrow(() -> new TrainerNotFoundException(id));
    }

    private void validateCreate(TrainerCreateRequest request) {
        validateNames(request.firstName(), request.lastName());
    }

    private void validateUpdate(TrainerUpdateRequest request) {
        validateNames(request.firstName(), request.lastName());
    }

    private void validateNames(String firstName, String lastName) {
        if (firstName.isBlank()) {
            throw new InvalidProfileException("Trainer first name must not be blank");
        }
        if (lastName.isBlank()) {
            throw new InvalidProfileException("Trainer last name must not be blank");
        }
    }
}
