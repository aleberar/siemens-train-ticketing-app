package com.group11.ticketing_app.service;

import com.group11.ticketing_app.dto.TrainRequest;
import com.group11.ticketing_app.dto.TrainResponse;
import com.group11.ticketing_app.entity.Train;
import com.group11.ticketing_app.exception.BadRequestException;
import com.group11.ticketing_app.exception.ResourceNotFoundException;
import com.group11.ticketing_app.repository.BookingRepository;
import com.group11.ticketing_app.repository.TrainRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TrainService {

    private final TrainRepository trainRepository;
    private final RouteService routeService;
    private final BookingRepository bookingRepository;

    public TrainService(TrainRepository trainRepository, RouteService routeService, BookingRepository bookingRepository) {
        this.trainRepository = trainRepository;
        this.routeService = routeService;
        this.bookingRepository = bookingRepository;
    }

    public List<TrainResponse> findAll() {
        return trainRepository.findAll().stream().map(this::toResponse).toList();
    }

    public TrainResponse findById(Long id) {
        return toResponse(getTrain(id));
    }

    @Transactional
    public TrainResponse create(TrainRequest request) {
        Train train = new Train(
                request.trainNumber(),
                routeService.getRoute(request.routeId()),
                request.departureTime(),
                request.capacity()
        );
        return toResponse(trainRepository.save(train));
    }

    @Transactional
    public TrainResponse update(Long id, TrainRequest request) {
        Train train = getTrain(id);
        int bookedSeats = bookingRepository.countBookedSeatsByTrainId(id);
        if (request.capacity() < bookedSeats) {
            throw new BadRequestException("Cannot set capacity to " + request.capacity()
                    + ". Train " + train.getTrainNumber() + " already has " + bookedSeats + " booked seat(s).");
        }
        train.setTrainNumber(request.trainNumber());
        train.setRoute(routeService.getRoute(request.routeId()));
        train.setDepartureTime(request.departureTime());
        train.setCapacity(request.capacity());
        return toResponse(train);
    }

    @Transactional
    public void delete(Long id) {
        if (bookingRepository.existsByTrainId(id)) {
            throw new BadRequestException("Cannot delete train with existing bookings. Remove bookings first or keep the train for audit history.");
        }
        trainRepository.delete(getTrain(id));
    }

    public Train getTrain(Long id) {
        return trainRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Train with id " + id + " was not found"));
    }

    public Train getTrainForUpdate(Long id) {
        return trainRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Train with id " + id + " was not found"));
    }

    public TrainResponse toResponse(Train train) {
        int availableSeats = train.getCapacity() - bookingRepository.countBookedSeatsByTrainId(train.getId());
        return new TrainResponse(
                train.getId(),
                train.getTrainNumber(),
                train.getRoute().getId(),
                train.getRoute().getName(),
                train.getDepartureTime(),
                train.getCapacity(),
                availableSeats,
                train.getStatus(),
                train.getDelayMinutes(),
                train.getDelayReason()
        );
    }
}
