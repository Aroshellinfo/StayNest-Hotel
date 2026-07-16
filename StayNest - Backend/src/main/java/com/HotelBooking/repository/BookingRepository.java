package com.HotelBooking.repository;

import com.HotelBooking.entity.Booking;
import com.HotelBooking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserOrderByIdDesc(User user);
    List<Booking> findByUserId(Long userId);
}
