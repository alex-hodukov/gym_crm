package com.gym.crm.service;

import com.gym.crm.dto.request.Credentials;
import com.gym.crm.dto.request.TrainerCreateRequest;
import com.gym.crm.dto.request.TrainerUpdateRequest;
import com.gym.crm.dto.response.Trainer;
import com.gym.crm.entity.TrainerEntity;
import com.gym.crm.entity.UserEntity;
import com.gym.crm.exception.TrainerNotFoundException;
import com.gym.crm.mapper.TrainerMapper;
import com.gym.crm.repository.TrainerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TrainerService {
    private static final Logger log = LoggerFactory.getLogger(TrainerService.class);

    private TrainerRepository trainerRepository;
    private CredentialService credentialService;
    private TrainerMapper trainerMapper;

    @Autowired
    public void setTrainerRepository(TrainerRepository trainerRepository) { this.trainerRepository = trainerRepository; }

    @Autowired
    public void setCredentialService(CredentialService credentialService) { this.credentialService = credentialService; }

    @Autowired
    public void setTrainerMapper(TrainerMapper trainerMapper) { this.trainerMapper = trainerMapper; }

    public Trainer createProfile(TrainerCreateRequest request) {
        Credentials credentials = credentialService.generate(request.firstName(), request.lastName());

        UserEntity user = new UserEntity(request.firstName().trim(), request.lastName().trim(),
                credentials.username(), credentials.password(), true);
        TrainerEntity trainer = trainerMapper.toEntity(request, user);
        TrainerEntity created = trainerRepository.save(trainer);

        log.info("Created trainer profile id={}", created.getId());
        return trainerMapper.toResponse(created);
    }

    public Trainer updateProfile(long id, TrainerUpdateRequest request) {
        TrainerEntity trainer = trainerRepository.findById(id)
                .orElseThrow(() -> new TrainerNotFoundException(id));

        TrainerEntity updatedTrainer = trainerMapper.updateEntity(request, trainer);
        TrainerEntity updated = trainerRepository.save(updatedTrainer);

        log.info("Updated trainer profile id={}", id);
        return trainerMapper.toResponse(updated);
    }

    public Trainer selectProfile(String username) {
        return trainerRepository.findByUsernameIgnoreCase(username)
                .map(trainerMapper::toResponse)
                .orElseThrow(() -> new TrainerNotFoundException(username));
    }
}
