package com.group11.ticketing_app.service;

import com.group11.ticketing_app.dto.StationRequest;
import com.group11.ticketing_app.dto.StationResponse;
import com.group11.ticketing_app.entity.Station;
import com.group11.ticketing_app.exception.ResourceNotFoundException;
import com.group11.ticketing_app.exception.BadRequestException;
import com.group11.ticketing_app.repository.RouteStopRepository;
import com.group11.ticketing_app.repository.StationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StationService {

    private final StationRepository stationRepository;
    private final RouteStopRepository routeStopRepository;

    public StationService(StationRepository stationRepository, RouteStopRepository routeStopRepository) {
        this.stationRepository = stationRepository;
        this.routeStopRepository = routeStopRepository;
    }

    public List<StationResponse> findAll() {
        return stationRepository.findAll().stream().map(this::toResponse).toList();
    }

    public StationResponse findById(Long id) {
        return toResponse(getStation(id));
    }

    @Transactional
    public StationResponse create(StationRequest request) {
        Station station = stationRepository.save(new Station(request.name(), request.code().toUpperCase()));
        return toResponse(station);
    }

    @Transactional
    public StationResponse update(Long id, StationRequest request) {
        Station station = getStation(id);
        station.setName(request.name());
        station.setCode(request.code().toUpperCase());
        return toResponse(station);
    }

    @Transactional
    public void delete(Long id) {
        if (routeStopRepository.existsByStationId(id)) {
            throw new BadRequestException("Cannot delete station because it is used by one or more routes.");
        }
        stationRepository.delete(getStation(id));
    }

    public Station getStation(Long id) {
        return stationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Station with id " + id + " was not found"));
    }

    private StationResponse toResponse(Station station) {
        return new StationResponse(station.getId(), station.getName(), station.getCode());
    }
}
