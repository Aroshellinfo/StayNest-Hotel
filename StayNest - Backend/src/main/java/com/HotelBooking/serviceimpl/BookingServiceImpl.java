package com.HotelBooking.serviceimpl;

import com.HotelBooking.entity.*;
import com.HotelBooking.exception.ApiException;
import com.HotelBooking.exception.BadRequestException;
import com.HotelBooking.exception.ResourceNotFoundException;
import com.HotelBooking.repository.*;
import com.HotelBooking.service.BookingService;
import com.HotelBooking.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
public class BookingServiceImpl implements BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingServiceImpl.class);

  
    private static final Set<String> ROOM_RELEASING_STATUSES = Set.of("cancelled", "failed");

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final DiningOutletRepository diningOutletRepository;
    private final ExperienceRepository experienceRepository;
    private final OfferRepository offerRepository;
    private final UserService userService;
    private final EmailService emailService;

    public BookingServiceImpl(BookingRepository bookingRepository,
                              RoomRepository roomRepository,
                              DiningOutletRepository diningOutletRepository,
                              ExperienceRepository experienceRepository,
                              OfferRepository offerRepository,
                              UserService userService,EmailService emailService) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.diningOutletRepository = diningOutletRepository;
        this.experienceRepository = experienceRepository;
        this.offerRepository = offerRepository;
        this.userService = userService;
        this.emailService=emailService;
    }

    @Override
    public List<Booking> getAllBookings() {
        log.debug("Fetching all bookings from repository");
        return bookingRepository.findAll();
    }

    @Override
    public List<Booking> getBookingsForCurrentUser() {
        User user = userService.getCurrentUser();
        log.debug("Fetching bookings for user id={}", user.getId());
        return bookingRepository.findByUserOrderByIdDesc(user);
    }

    @Override
    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Booking not found: id={}", id);
                    return new ResourceNotFoundException("Booking not found: " + id);
                });
    }

    @Override
    @Transactional
    public Booking createBooking(Booking booking) {
        User currentUser = userService.getCurrentUser();
        log.info("Creating booking for user id={}, category='{}'", currentUser.getId(), booking.getCategory());

        validate(booking);

        String category = booking.getCategory().toLowerCase();

        switch (category) {
            case "rooms" -> {
                Room room = roomRepository.findById(requireItemId(booking))
                        .orElseThrow(() -> {
                            log.warn("Room not found: id={}", booking.getItemId());
                            return new ResourceNotFoundException("Room not found: " + booking.getItemId());
                        });
                if (!"available".equalsIgnoreCase(room.getStatus())) {
                    log.warn("Attempted to book unavailable room: id={}, name='{}', status='{}'",
                            room.getId(), room.getName(), room.getStatus());
                    throw new ApiException("Room is no longer available: " + room.getName());
                }
                room.setStatus("Booked");

              
                LocalDate checkOutDate = LocalDate.parse(booking.getCheckOut());
                room.setAvailableFrom(checkOutDate.plusDays(1));

                roomRepository.save(room);
                booking.setRoom(room);
                booking.setItemName(room.getName());
                log.info("Room '{}' (id={}) marked as Booked, availableFrom={}",
                        room.getName(), room.getId(), room.getAvailableFrom());
            }
            case "dining" -> {
                DiningOutlet outlet = diningOutletRepository.findById(requireItemId(booking))
                        .orElseThrow(() -> {
                            log.warn("Dining outlet not found: id={}", booking.getItemId());
                            return new ResourceNotFoundException("Food & Drinks outlet not found: " + booking.getItemId());
                        });
                booking.setDiningOutlet(outlet);
                booking.setItemName(outlet.getName());
            }
            case "experience" -> {
                Experience experience = experienceRepository.findById(requireItemId(booking))
                        .orElseThrow(() -> {
                            log.warn("Experience not found: id={}", booking.getItemId());
                            return new ResourceNotFoundException("Experience not found: " + booking.getItemId());
                        });
                booking.setExperience(experience);
                booking.setItemName(experience.getName());
            }
            case "offers" -> {
                Offer offer = offerRepository.findById(requireItemId(booking))
                        .orElseThrow(() -> {
                            log.warn("Offer not found: id={}", booking.getItemId());
                            return new ResourceNotFoundException("Offer not found: " + booking.getItemId());
                        });
                booking.setOffer(offer);
                booking.setItemName(offer.getName());
            }
            default -> {
                log.warn("Unknown booking category attempted: '{}'", booking.getCategory());
                throw new BadRequestException("Unknown booking category: " + booking.getCategory());
            }
        }

        booking.setId(null);
        booking.setUser(currentUser);
        if (booking.getGuest() == null || booking.getGuest().isBlank()) {
            booking.setGuest(currentUser.getUsername());
        }
        booking.setStatus("Pending");
        if (booking.getAmount() == null) {
            booking.setAmount(0d);
        }

        Booking saved = bookingRepository.save(booking);
        log.info("Booking created successfully: id={}, category='{}', itemName='{}', user='{}'",
                saved.getId(), saved.getCategory(), saved.getItemName(), currentUser.getUsername());

        emailService.sendBookingNotificationToAdmin(saved);
        emailService.sendBookingConfirmationToUser(saved);

        return saved;
    }

    @Override
    @Transactional
    public Booking updateBooking(Long id, Booking updated) {
        log.info("Updating booking id={}", id);

        Booking booking = getBookingById(id);
        validate(updated);

        String oldStatus = booking.getStatus();

        booking.setGuest(updated.getGuest());
        booking.setCategory(updated.getCategory());
        booking.setItemName(updated.getItemName());
        booking.setCheckIn(updated.getCheckIn());
        booking.setCheckOut(updated.getCheckOut());
        booking.setBookingDate(updated.getBookingDate());
        booking.setReservationTime(updated.getReservationTime());
        booking.setGuests(updated.getGuests());
        booking.setAmount(updated.getAmount() != null ? updated.getAmount() : 0d);
        if (updated.getStatus() != null && !updated.getStatus().isBlank()) {
            booking.setStatus(updated.getStatus());
        }

        Booking saved = bookingRepository.save(booking);
        log.info("Booking id={} updated successfully, status='{}'", saved.getId(), saved.getStatus());

        boolean wasReleasing = isRoomReleasingStatus(oldStatus);
        boolean nowReleasing = isRoomReleasingStatus(saved.getStatus());

        if (!wasReleasing && nowReleasing
                && "rooms".equalsIgnoreCase(saved.getCategory())
                && saved.getRoom() != null) {
            Room room = saved.getRoom();
            room.setStatus("Available");
            room.setAvailableFrom(null);
            roomRepository.save(room);
            log.info("Room '{}' (id={}) released back to Available - booking id={} status changed to '{}'",
                    room.getName(), room.getId(), saved.getId(), saved.getStatus());
        }

        return saved;
    }

    @Override
    @Transactional
    public void deleteBooking(Long id) {
        Booking booking = getBookingById(id);

        if (!isRoomReleasingStatus(booking.getStatus())
                && "rooms".equalsIgnoreCase(booking.getCategory())
                && booking.getRoom() != null) {
            Room room = booking.getRoom();
            room.setStatus("Available");
            room.setAvailableFrom(null);
            roomRepository.save(room);
            log.info("Room '{}' (id={}) released back to Available - booking id={} deleted",
                    room.getName(), room.getId(), id);
        }

        bookingRepository.deleteById(id);
        log.info("Booking id={} deleted", id);
    }

    private Long requireItemId(Booking booking) {
        if (booking.getItemId() == null) {
            log.warn("itemId missing for category='{}'", booking.getCategory());
            throw new BadRequestException("itemId is required for " + booking.getCategory() + " bookings");
        }
        return booking.getItemId();
    }

    private boolean isRoomReleasingStatus(String status) {
        return status != null && ROOM_RELEASING_STATUSES.contains(status.toLowerCase());
    }

  
    private void validate(Booking booking) {
        if (booking.getCategory() == null || booking.getCategory().isBlank()) {
            throw new BadRequestException("Category is required");
        }
        String category = booking.getCategory().toLowerCase();
        boolean needsStayDates = category.equals("rooms") || category.equals("experience");
        boolean needsBookingDate = category.equals("dining") || category.equals("offers");

        if (needsStayDates) {
            if (booking.getCheckIn() == null || booking.getCheckOut() == null) {
                throw new BadRequestException("Check-in and check-out dates are required");
            }
            LocalDate in;
            LocalDate out;
            try {
                in = LocalDate.parse(booking.getCheckIn());
                out = LocalDate.parse(booking.getCheckOut());
            } catch (Exception e) {
                throw new BadRequestException("Dates must be in YYYY-MM-DD format");
            }
            if (in.isBefore(LocalDate.now())) {
                throw new BadRequestException("Check-in cannot be in the past");
            }
            if (!out.isAfter(in)) {
                throw new BadRequestException("Check-out must be at least one day after check-in");
            }
        } else if (needsBookingDate) {
            if (booking.getBookingDate() == null || booking.getBookingDate().isBlank()) {
                throw new BadRequestException(
                        category.equals("dining") ? "Reservation date is required" : "Redemption date is required");
            }
            LocalDate date;
            try {
                date = LocalDate.parse(booking.getBookingDate());
            } catch (Exception e) {
                throw new BadRequestException("Date must be in YYYY-MM-DD format");
            }
            if (date.isBefore(LocalDate.now())) {
                throw new BadRequestException("Date cannot be in the past");
            }
            if (category.equals("dining")
                    && (booking.getReservationTime() == null || booking.getReservationTime().isBlank())) {
                throw new BadRequestException("Reservation time is required");
            }
        }
    }
}