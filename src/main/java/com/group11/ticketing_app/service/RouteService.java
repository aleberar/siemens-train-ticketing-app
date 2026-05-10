package com.group11.ticketing_app.service;

import com.group11.ticketing_app.dto.RouteRequest;
import com.group11.ticketing_app.dto.RouteResponse;
import com.group11.ticketing_app.dto.RouteStopRequest;
import com.group11.ticketing_app.dto.RouteStopResponse;
import com.group11.ticketing_app.entity.Route;
import com.group11.ticketing_app.entity.RouteStop;
import com.group11.ticketing_app.exception.BadRequestException;
import com.group11.ticketing_app.exception.ResourceNotFoundException;
import com.group11.ticketing_app.repository.RouteRepository;
import com.group11.ticketing_app.repository.StationRepository;
import com.group11.ticketing_app.repository.TrainRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class RouteService {

    private final RouteRepository routeRepository;
    private final StationRepository stationRepository;
    private final TrainRepository trainRepository;

    public RouteService(RouteRepository routeRepository, StationRepository stationRepository, TrainRepository trainRepository) {
        this.routeRepository = routeRepository;
        this.stationRepository = stationRepository;
        this.trainRepository = trainRepository;
    }

    public List<RouteResponse> findAll() {
        return routeRepository.findAll().stream().map(this::toResponse).toList();
    }

    public RouteResponse findById(Long id) {
        return toResponse(getRoute(id));
    }

    @Transactional
    public RouteResponse create(RouteRequest request) {
        Route route = new Route(request.name());
        route.replaceStops(buildStops(request.stops()));
        return toResponse(routeRepository.save(route));
    }

    @Transactional
    public RouteResponse update(Long id, RouteRequest request) {
        Route route = getRoute(id);
        route.setName(request.name());
        route.replaceStops(buildStops(request.stops()));
        return toResponse(route);
    }

    @Transactional
    public void delete(Long id) {
        if (trainRepository.existsByRouteId(id)) {
            throw new BadRequestException("Cannot delete route because one or more trains are assigned to it.");
        }
        routeRepository.delete(getRoute(id));
    }

    public Route getRoute(Long id) {
        return routeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Route with id " + id + " was not found"));
    }

    public RouteResponse toResponse(Route route) {
        return new RouteResponse(
                route.getId(),
                route.getName(),
                route.getStops().stream()
                        .sorted(Comparator.comparingInt(RouteStop::getStopOrder))
                        .map(stop -> new RouteStopResponse(
                                stop.getStation().getId(),
                                stop.getStation().getName(),
                                stop.getStation().getCode(),
                                stop.getStopOrder(),
                                stop.getArrivalMinutesFromStart(),
                                stop.getDepartureMinutesFromStart()
                        ))
                        .toList()
        );
    }

    private List<RouteStop> buildStops(List<RouteStopRequest> stopRequests) {
        validateStops(stopRequests);
        return stopRequests.stream()
                .sorted(Comparator.comparingInt(RouteStopRequest::stopOrder))
                .map(stop -> new RouteStop(
                        stationRepository.findById(stop.stationId())
                                .orElseThrow(() -> new ResourceNotFoundException("Station with id " + stop.stationId() + " was not found")),
                        stop.stopOrder(),
                        stop.arrivalMinutesFromStart(),
                        stop.departureMinutesFromStart()
                ))
                .toList();
    }

    private void validateStops(List<RouteStopRequest> stops) {
        Set<Integer> orders = new HashSet<>();
        Set<Long> stations = new HashSet<>();
        int previousDeparture = -1;

        for (RouteStopRequest stop : stops.stream().sorted(Comparator.comparingInt(RouteStopRequest::stopOrder)).toList()) {
            if (!orders.add(stop.stopOrder())) {
                throw new BadRequestException("Route stop order values must be unique");
            }
            if (!stations.add(stop.stationId())) {
                throw new BadRequestException("A station can appear only once in the same route");
            }
            if (stop.departureMinutesFromStart() < stop.arrivalMinutesFromStart()) {
                throw new BadRequestException("Route stop departure time cannot be before arrival time");
            }
            if (stop.arrivalMinutesFromStart() <= previousDeparture) {
                throw new BadRequestException("Route stop times must increase along the route");
            }
            previousDeparture = stop.departureMinutesFromStart();
        }
    }
}
