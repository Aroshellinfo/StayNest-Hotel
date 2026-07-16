package com.HotelBooking.controller;

import com.HotelBooking.constants.AppConstants;
import com.HotelBooking.entity.Offer;
import com.HotelBooking.exception.BadRequestException;
import com.HotelBooking.exception.ResourceNotFoundException;
import com.HotelBooking.responseEntity.ApiResponse;
import com.HotelBooking.responseEntity.OfferRequest;
import com.HotelBooking.service.OfferService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(AppConstants.OFFERS_BASE)
public class OfferController {

    private static final Logger log = LoggerFactory.getLogger(OfferController.class);

    private final OfferService offerService;

    public OfferController(OfferService offerService) {
        this.offerService = offerService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Offer>>> getAll() {
        log.info("API called: Get All Offers");

        List<Offer> offers = offerService.getAllOffers();

       
        return ResponseEntity.ok(ApiResponse.success(offers));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Offer>> getOne(@PathVariable Long id) {
        if (id == null || id <= 0) {
            throw new BadRequestException("Invalid offer ID: " + id);
        }

        log.info("API called: Get Offer by id: {}", id);

        Offer offer = offerService.getOfferById(id);
        return ResponseEntity.ok(ApiResponse.success(offer));
    }

   
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Offer>> create(@ModelAttribute OfferRequest request) {

        if (request == null) {
            throw new BadRequestException("Offer request must not be null");
        }

        log.info("API called: Create Offer, name='{}'", request.getName());

        Offer created = offerService.createOffer(request);

        log.info("Offer created successfully: id={}, name='{}'", created.getId(), created.getName());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Offer created successfully", created));
    }

   
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Offer>> update(
            @PathVariable Long id,
            @ModelAttribute OfferRequest request) {

        if (id == null || id <= 0) {
            throw new BadRequestException("Invalid offer ID: " + id);
        }
        if (request == null) {
            throw new BadRequestException("Offer update data must not be null");
        }

        log.info("API called: Update Offer id: {}", id);

        Offer existing = offerService.getOfferById(id);
        if (existing == null) {
            throw new ResourceNotFoundException("Offer not found: " + id);
        }

        Offer updated = offerService.updateOffer(id, request);

        log.info("Offer updated successfully for id: {}", id);

        return ResponseEntity.ok(ApiResponse.success("Offer updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {

        if (id == null || id <= 0) {
            throw new BadRequestException("Invalid offer ID: " + id);
        }

        log.warn("API called: Delete Offer id: {}", id);

        Offer existing = offerService.getOfferById(id);
        if (existing == null) {
            throw new ResourceNotFoundException("Offer not found: " + id);
        }

        offerService.deleteOffer(id);

        log.info("Offer deleted successfully id: {}", id);

        return ResponseEntity.ok(ApiResponse.success("Offer deleted successfully", null));
    }
}