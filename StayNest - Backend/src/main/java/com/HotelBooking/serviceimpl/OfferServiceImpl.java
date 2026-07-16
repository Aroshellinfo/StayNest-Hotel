package com.HotelBooking.serviceimpl;

import com.HotelBooking.constants.AppConstants;
import com.HotelBooking.entity.Offer;
import com.HotelBooking.exception.BadRequestException;
import com.HotelBooking.exception.ResourceNotFoundException;
import com.HotelBooking.repository.OfferRepository;
import com.HotelBooking.responseEntity.OfferRequest;
import com.HotelBooking.service.FileStorageService;
import com.HotelBooking.service.OfferService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OfferServiceImpl implements OfferService {

    private static final Logger log = LoggerFactory.getLogger(OfferServiceImpl.class);

    private final OfferRepository offerRepository;
    private final FileStorageService fileStorageService;

    public OfferServiceImpl(OfferRepository offerRepository, FileStorageService fileStorageService) {
        this.offerRepository = offerRepository;
        this.fileStorageService = fileStorageService;
    }

    @Override
    public List<Offer> getAllOffers() {
        log.debug("Fetching all offers from repository");
        return offerRepository.findAll();
    }

    @Override
    public Offer getOfferById(Long id) {
        return offerRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Offer not found: id={}", id);
                    return new ResourceNotFoundException("Offer not found: " + id);
                });
    }

    @Override
    public Offer createOffer(OfferRequest request) {
        log.info("Creating offer '{}', discount={}, validTill='{}'",
                request.getName(), request.getDiscount(), request.getValidTill());

        validate(request);

        Offer offer = new Offer();
        offer.setName(request.getName());
        offer.setDiscount(request.getDiscount());
        offer.setValidTill(request.getValidTill());
        offer.setDescription(request.getDescription());
        offer.setStatus(request.getStatus());

    
        if (request.getImage() != null && !request.getImage().isEmpty()) {
            offer.setImageUrl(fileStorageService.store(request.getImage(), AppConstants.OFFERS_IMAGE_FOLDER));
        }

        Offer saved = offerRepository.save(offer);
        log.info("Offer saved successfully: id={}, name='{}'", saved.getId(), saved.getName());

        return saved;
    }

    @Override
    public Offer updateOffer(Long id, OfferRequest request) {
        log.info("Updating offer id={}", id);

        validate(request);
        Offer offer = getOfferById(id);

        offer.setName(request.getName());
        offer.setDiscount(request.getDiscount());
        offer.setValidTill(request.getValidTill());
        offer.setDescription(request.getDescription());
        offer.setStatus(request.getStatus());

        
        if (request.getImage() != null && !request.getImage().isEmpty()) {
            fileStorageService.delete(offer.getImageUrl());
            offer.setImageUrl(fileStorageService.store(request.getImage(), AppConstants.OFFERS_IMAGE_FOLDER));
        }

        Offer saved = offerRepository.save(offer);
        log.info("Offer id={} updated successfully", saved.getId());

        return saved;
    }

    @Override
    public void deleteOffer(Long id) {
        log.info("Deleting offer id={}", id);

        Offer offer = getOfferById(id);
        offerRepository.delete(offer);

        log.info("Offer id={} deleted successfully", id);
    }

    private void validate(OfferRequest request) {
        if (request == null) {
            throw new BadRequestException("Offer request must not be null");
        }
        if (request.getName() == null || request.getName().isBlank()) {
            throw new BadRequestException("Offer name is required");
        }
        if (request.getDiscount() == null || request.getDiscount() < 0 || request.getDiscount() > 100) {
            throw new BadRequestException("Discount must be between 0 and 100");
        }
        if (request.getValidTill() == null || request.getValidTill().isBlank()) {
            throw new BadRequestException("Valid-till date is required");
        }
        if (request.getStatus() == null || request.getStatus().isBlank()) {
            throw new BadRequestException("Status is required");
        }
    }
}