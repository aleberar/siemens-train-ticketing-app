package com.group11.ticketing_app.repository;

import com.group11.ticketing_app.entity.Train;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TrainRepository extends JpaRepository<Train, Long> {
    boolean existsByRouteId(Long routeId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Train t where t.id = :id")
    Optional<Train> findByIdForUpdate(@Param("id") Long id);
}
