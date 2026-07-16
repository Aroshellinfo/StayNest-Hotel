package com.HotelBooking.service;

import com.HotelBooking.entity.Offer;
import com.HotelBooking.responseEntity.OfferRequest;

import java.util.List;

public interface OfferService {
    List<Offer> getAllOffers();
    Offer getOfferById(Long id);
    Offer createOffer(OfferRequest request);
    Offer updateOffer(Long id, OfferRequest request);
    void deleteOffer(Long id);
}