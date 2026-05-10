package com.group11.ticketing_app.service;

import com.group11.ticketing_app.dto.BookingRequest;
import com.group11.ticketing_app.dto.BookingResponse;
import com.group11.ticketing_app.entity.Booking;
import com.group11.ticketing_app.entity.Train;
import com.group11.ticketing_app.exception.OverbookingException;
import com.group11.ticketing_app.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TrainService trainService;
    private final EmailService emailService;

    public BookingService(BookingRepository bookingRepository, TrainService trainService, EmailService emailService) {
        this.bookingRepository = bookingRepository;
        this.trainService = trainService;
        this.emailService = emailService;
    }

    @Transactional
    public BookingResponse book(BookingRequest request) {
        Train train = trainService.getTrainForUpdate(request.trainId());
        int availableSeats = getAvailableSeats(train);

        if (request.numberOfTickets() > availableSeats) {
            throw new OverbookingException("Cannot book " + request.numberOfTickets()
                    + " ticket(s). Only " + availableSeats + " seat(s) are available on train "
                    + train.getTrainNumber() + ".");
        }

        Booking booking = bookingRepository.save(new Booking(
                train,
                request.customerName(),
                request.customerEmail(),
                request.numberOfTickets()
        ));

        int remainingSeats = availableSeats - request.numberOfTickets();
        emailService.sendEmail(
                booking.getCustomerEmail(),
                "Booking confirmation for train " + train.getTrainNumber(),
                "Hello " + booking.getCustomerName() + ",\n\n"
                        + "Your booking was confirmed.\n"
                        + "Train: " + train.getTrainNumber() + "\n"
                        + "Route: " + train.getRoute().getName() + "\n"
                        + "Departure: " + train.getDepartureTime() + "\n"
                        + "Tickets: " + booking.getNumberOfTickets() + "\n"
                        + "Booking id: " + booking.getId()
        );

        return toResponse(booking, remainingSeats);
    }

    public List<BookingResponse> findByTrain(Long trainId) {
        Train train = trainService.getTrain(trainId);
        int remainingSeats = getAvailableSeats(train);
        return bookingRepository.findByTrainId(trainId).stream()
                .map(booking -> toResponse(booking, remainingSeats))
                .toList();
    }

    public int getAvailableSeats(Train train) {
        return train.getCapacity() - bookingRepository.countBookedSeatsByTrainId(train.getId());
    }

    private BookingResponse toResponse(Booking booking, int remainingSeats) {
        return new BookingResponse(
                booking.getId(),
                booking.getTrain().getId(),
                booking.getTrain().getTrainNumber(),
                booking.getCustomerName(),
                booking.getCustomerEmail(),
                booking.getNumberOfTickets(),
                remainingSeats,
                booking.getBookedAt()
        );
    }
}
