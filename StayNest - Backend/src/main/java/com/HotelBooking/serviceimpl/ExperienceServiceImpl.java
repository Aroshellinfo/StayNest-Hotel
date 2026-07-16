package com.HotelBooking.serviceimpl;

import com.HotelBooking.constants.AppConstants;
import com.HotelBooking.entity.Experience;
import com.HotelBooking.exception.BadRequestException;
import com.HotelBooking.exception.ResourceNotFoundException;
import com.HotelBooking.repository.ExperienceRepository;
import com.HotelBooking.responseEntity.ExperienceRequest;
import com.HotelBooking.service.ExperienceService;
import com.HotelBooking.service.FileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExperienceServiceImpl implements ExperienceService {

    private static final Logger log = LoggerFactory.getLogger(ExperienceServiceImpl.class);

    private final ExperienceRepository experienceRepository;
    private final FileStorageService fileStorageService;

    public ExperienceServiceImpl(ExperienceRepository experienceRepository, FileStorageService fileStorageService) {
        this.experienceRepository = experienceRepository;
        this.fileStorageService = fileStorageService;
    }

    @Override
    public List<Experience> getAllExperiences() {
        log.debug("Fetching all experiences from repository");
        return experienceRepository.findAll();
    }

    @Override
    public Experience getExperienceById(Long id) {
        return experienceRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Experience not found: id={}", id);
                    return new ResourceNotFoundException("Experience not found: " + id);
                });
    }

    @Override
    public Experience createExperience(ExperienceRequest request) {
        log.info("Creating experience '{}', price={}, slotsLeft={}",
                request.getName(), request.getPrice(), request.getSlotsLeft());

        validate(request);

        Experience experience = new Experience();
        experience.setName(request.getName());
        experience.setDuration(request.getDuration());
        experience.setPrice(request.getPrice());
        experience.setSlotsLeft(request.getSlotsLeft());
        experience.setDescription(request.getDescription());
        experience.setStatus(request.getStatus());

      
        if (request.getImage() != null && !request.getImage().isEmpty()) {
            experience.setImageUrl(fileStorageService.store(request.getImage(), AppConstants.EXPERIENCES_IMAGE_FOLDER));
        }

        Experience saved = experienceRepository.save(experience);
        log.info("Experience saved successfully: id={}, name='{}'", saved.getId(), saved.getName());

        return saved;
    }

    @Override
    public Experience updateExperience(Long id, ExperienceRequest request) {
        log.info("Updating experience id={}", id);

        validate(request);
        Experience experience = getExperienceById(id);

        experience.setName(request.getName());
        experience.setDuration(request.getDuration());
        experience.setPrice(request.getPrice());
        experience.setSlotsLeft(request.getSlotsLeft());
        experience.setDescription(request.getDescription());
        experience.setStatus(request.getStatus());

       
        if (request.getImage() != null && !request.getImage().isEmpty()) {
            fileStorageService.delete(experience.getImageUrl());
            experience.setImageUrl(fileStorageService.store(request.getImage(), AppConstants.EXPERIENCES_IMAGE_FOLDER));
        }

        Experience saved = experienceRepository.save(experience);
        log.info("Experience id={} updated successfully", saved.getId());

        return saved;
    }

    @Override
    public void deleteExperience(Long id) {
        log.info("Deleting experience id={}", id);

        Experience experience = getExperienceById(id);
        experienceRepository.delete(experience);

        log.info("Experience id={} deleted successfully", id);
    }

    private void validate(ExperienceRequest request) {
        if (request == null) {
            throw new BadRequestException("Experience request must not be null");
        }
        if (request.getName() == null || request.getName().isBlank()) {
            throw new BadRequestException("Experience name is required");
        }
        if (request.getDuration() == null || request.getDuration().isBlank()) {
            throw new BadRequestException("Duration is required");
        }
        if (request.getPrice() == null || request.getPrice() < 0) {
            throw new BadRequestException("Price must be a non-negative number");
        }
        if (request.getSlotsLeft() == null || request.getSlotsLeft() < 0) {
            throw new BadRequestException("Slots left must be zero or more");
        }
        if (request.getStatus() == null || request.getStatus().isBlank()) {
            throw new BadRequestException("Status is required");
        }
    }
}