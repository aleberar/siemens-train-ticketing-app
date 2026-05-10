package com.group11.ticketing_app.controller;

import com.group11.ticketing_app.dto.BookingResponse;
import com.group11.ticketing_app.dto.DelayRequest;
import com.group11.ticketing_app.dto.TrainRequest;
import com.group11.ticketing_app.dto.TrainResponse;
import com.group11.ticketing_app.service.BookingService;
import com.group11.ticketing_app.service.DelayService;
import com.group11.ticketing_app.service.TrainService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/trains")
public class TrainController {

    private final TrainService trainService;
    private final BookingService bookingService;
    private final DelayService delayService;

    public TrainController(TrainService trainService, BookingService bookingService, DelayService delayService) {
        this.trainService = trainService;
        this.bookingService = bookingService;
        this.delayService = delayService;
    }

    @GetMapping
    public List<TrainResponse> findAll() {
        return trainService.findAll();
    }

    @GetMapping("/{id}")
    public TrainResponse findById(@PathVariable Long id) {
        return trainService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TrainResponse create(@Valid @RequestBody TrainRequest request) {
        return trainService.create(request);
    }

    @PutMapping("/{id}")
    public TrainResponse update(@PathVariable Long id, @Valid @RequestBody TrainRequest request) {
        return trainService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        trainService.delete(id);
    }

    @GetMapping("/{id}/bookings")
    public List<BookingResponse> findBookings(@PathVariable Long id) {
        return bookingService.findByTrain(id);
    }

    @PutMapping("/{id}/delay")
    public TrainResponse markDelayed(@PathVariable Long id, @Valid @RequestBody DelayRequest request) {
        return delayService.markDelayed(id, request.delayMinutes(), request.reason());
    }
}
