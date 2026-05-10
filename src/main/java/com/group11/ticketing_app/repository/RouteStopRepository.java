package com.group11.ticketing_app.repository;

import com.group11.ticketing_app.entity.RouteStop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RouteStopRepository extends JpaRepository<RouteStop, Long> {
    List<RouteStop> findByRouteIdOrderByStopOrderAsc(Long routeId);

    boolean existsByStationId(Long stationId);
}
