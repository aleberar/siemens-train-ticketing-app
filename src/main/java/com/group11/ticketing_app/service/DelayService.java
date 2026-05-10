package com.group11.ticketing_app.service;

import com.group11.ticketing_app.dto.TrainResponse;
import com.group11.ticketing_app.entity.Booking;
import com.group11.ticketing_app.entity.Train;
import com.group11.ticketing_app.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DelayService {

    private final TrainService trainService;
    private final BookingRepository bookingRepository;
    private final EmailService emailService;

    public DelayService(TrainService trainService, BookingRepository bookingRepository, EmailService emailService) {
        this.trainService = trainService;
        this.bookingRepository = bookingRepository;
        this.emailService = emailService;
    }

    @Transactional
    public TrainResponse markDelayed(Long trainId, int delayMinutes, String reason) {
        Train train = trainService.getTrain(trainId);
        train.markDelayed(delayMinutes, reason);

        List<Booking> affectedBookings = bookingRepository.findByTrainId(trainId);
        for (Booking booking : affectedBookings) {
            emailService.sendEmail(
                    booking.getCustomerEmail(),
                    "Delay notification for train " + train.getTrainNumber(),
                    "Hello " + booking.getCustomerName() + ",\n\n"
                            + "Train " + train.getTrainNumber() + " is delayed by " + delayMinutes + " minute(s).\n"
                            + "Reason: " + reason + "\n"
                            + "Updated departure time: " + train.getDepartureTime().plusMinutes(delayMinutes) + "\n"
                            + "Booking id: " + booking.getId()
            );
        }

        return trainService.toResponse(train);
    }
}
