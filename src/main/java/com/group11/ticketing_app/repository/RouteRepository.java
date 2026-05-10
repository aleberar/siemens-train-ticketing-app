package com.group11.ticketing_app.repository;

import com.group11.ticketing_app.entity.Route;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RouteRepository extends JpaRepository<Route, Long> {
}
