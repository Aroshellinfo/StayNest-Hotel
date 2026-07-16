package com.HotelBooking.serviceimpl;

import com.HotelBooking.constants.AppConstants;
import com.HotelBooking.entity.Room;
import com.HotelBooking.exception.BadRequestException;
import com.HotelBooking.exception.ResourceNotFoundException;
import com.HotelBooking.repository.RoomRepository;
import com.HotelBooking.responseEntity.RoomRequest;
import com.HotelBooking.service.FileStorageService;
import com.HotelBooking.service.RoomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomServiceImpl implements RoomService {

    private static final Logger log = LoggerFactory.getLogger(RoomServiceImpl.class);

    private final RoomRepository roomRepository;
    private final FileStorageService fileStorageService;

    public RoomServiceImpl(RoomRepository roomRepository, FileStorageService fileStorageService) {
        this.roomRepository = roomRepository;
        this.fileStorageService = fileStorageService;
    }

    @Override
    public List<Room> getAllRooms() {
        log.debug("Fetching all rooms from repository");
        return roomRepository.findAll();
    }

    @Override
    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Room not found: id={}", id);
                    return new ResourceNotFoundException("Room not found: " + id);
                });
    }

    @Override
    public Room createRoom(RoomRequest request) {
        log.info("Creating room '{}', category='{}', price={}, capacity={}",
                request.getName(), request.getCategory(), request.getPrice(), request.getCapacity());

        validate(request);
        if (request.getImage() == null || request.getImage().isEmpty()) {
            throw new BadRequestException("A room photo is required");
        }

        Room room = new Room();
        room.setName(request.getName());
        room.setCategory(request.getCategory());
        room.setPrice(request.getPrice());
        room.setCapacity(request.getCapacity());
        room.setDescription(request.getDescription());
        room.setStatus(request.getStatus());

      
        room.setImageUrl(fileStorageService.store(request.getImage(), AppConstants.ROOMS_IMAGE_FOLDER));

    
        room.setMorningFood(request.getMorningFood());
        room.setAfternoonFood(request.getAfternoonFood());
        room.setEveningFood(request.getEveningFood());
        room.setMaxPersons(request.getMaxPersons());
        room.setWifi(request.getWifi() != null && request.getWifi());
        room.setTv(request.getTv() != null && request.getTv());
        room.setAc(request.getAc() != null && request.getAc());
        room.setAvailableFrom(request.getAvailableFrom());

        Room saved = roomRepository.save(room);
        log.info("Room saved successfully: id={}, name='{}'", saved.getId(), saved.getName());

        return saved;
    }

    @Override
    public Room updateRoom(Long id, RoomRequest request) {
        log.info("Updating room id={}", id);

        validate(request);
        Room room = getRoomById(id);

        room.setName(request.getName());
        room.setCategory(request.getCategory());
        room.setPrice(request.getPrice());
        room.setCapacity(request.getCapacity());
        room.setDescription(request.getDescription());
        room.setStatus(request.getStatus());

        room.setMorningFood(request.getMorningFood());
        room.setAfternoonFood(request.getAfternoonFood());
        room.setEveningFood(request.getEveningFood());
        room.setMaxPersons(request.getMaxPersons());
        room.setWifi(request.getWifi() != null && request.getWifi());
        room.setTv(request.getTv() != null && request.getTv());
        room.setAc(request.getAc() != null && request.getAc());
        room.setAvailableFrom(request.getAvailableFrom());

       
        if (request.getImage() != null && !request.getImage().isEmpty()) {
            fileStorageService.delete(room.getImageUrl());
            room.setImageUrl(fileStorageService.store(request.getImage(), AppConstants.ROOMS_IMAGE_FOLDER));
        }

        Room saved = roomRepository.save(room);
        log.info("Room id={} updated successfully", saved.getId());

        return saved;
    }

    @Override
    public void deleteRoom(Long id) {
        log.info("Deleting room id={}", id);

        Room room = getRoomById(id);
        roomRepository.delete(room);

        log.info("Room id={} deleted successfully", id);
    }

    private void validate(RoomRequest request) {
        if (request == null) {
            throw new BadRequestException("Room request must not be null");
        }
        if (request.getName() == null || request.getName().isBlank()) {
            throw new BadRequestException("Room name is required");
        }
        if (request.getCategory() == null || request.getCategory().isBlank()) {
            throw new BadRequestException("Room category is required");
        }
        if (request.getPrice() == null || request.getPrice() < 0) {
            throw new BadRequestException("Room price must be a non-negative number");
        }
        if (request.getCapacity() == null || request.getCapacity() <= 0) {
            throw new BadRequestException("Room capacity must be a positive number");
        }
        if (request.getStatus() == null || request.getStatus().isBlank()) {
            throw new BadRequestException("Room status is required");
        }
        
    }
}