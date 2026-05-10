package com.group11.ticketing_app.repository;

import com.group11.ticketing_app.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByTrainId(Long trainId);

    boolean existsByTrainId(Long trainId);

    @Query("select coalesce(sum(b.numberOfTickets), 0) from Booking b where b.train.id = :trainId")
    int countBookedSeatsByTrainId(@Param("trainId") Long trainId);
}
