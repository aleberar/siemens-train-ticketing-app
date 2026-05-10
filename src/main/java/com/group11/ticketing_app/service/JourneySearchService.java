package com.group11.ticketing_app.service;

import com.group11.ticketing_app.dto.JourneyLegResponse;
import com.group11.ticketing_app.dto.JourneyResponse;
import com.group11.ticketing_app.entity.RouteStop;
import com.group11.ticketing_app.entity.Station;
import com.group11.ticketing_app.entity.Train;
import com.group11.ticketing_app.exception.BadRequestException;
import com.group11.ticketing_app.exception.NoRouteFoundException;
import com.group11.ticketing_app.repository.StationRepository;
import com.group11.ticketing_app.repository.TrainRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class JourneySearchService {

    private static final int MAX_LEGS = 4;
    private static final int MIN_TRANSFER_MINUTES = 10;

    private final StationRepository stationRepository;
    private final TrainRepository trainRepository;

    public JourneySearchService(StationRepository stationRepository, TrainRepository trainRepository) {
        this.stationRepository = stationRepository;
        this.trainRepository = trainRepository;
    }

    public List<JourneyResponse> searchByStationName(String fromStationName, String toStationName) {
        String normalizedFrom = normalizeSearchValue(fromStationName, "Departure station");
        String normalizedTo = normalizeSearchValue(toStationName, "Arrival station");
        validateDifferentStations(normalizedFrom, normalizedTo);

        Station from = stationRepository.findByNameIgnoreCase(normalizedFrom)
                .orElseThrow(() -> new NoRouteFoundException("Departure station " + normalizedFrom + " was not found"));
        Station to = stationRepository.findByNameIgnoreCase(normalizedTo)
                .orElseThrow(() -> new NoRouteFoundException("Arrival station " + normalizedTo + " was not found"));

        return search(from, to);
    }

    private List<JourneyResponse> search(Station from, Station to) {
        List<LegCandidate> candidates = buildLegCandidates();
        List<List<LegCandidate>> found = new ArrayList<>();
        searchRecursive(from.getId(), to.getId(), null, candidates, new ArrayList<>(), new HashSet<>(), found);

        if (found.isEmpty()) {
            throw new NoRouteFoundException("No route found between " + from.getName() + " and " + to.getName());
        }

        return found.stream()
                .map(this::toJourney)
                .sorted(Comparator.comparingInt(JourneyResponse::changeovers)
                        .thenComparing(JourneyResponse::arrivalTime)
                        .thenComparing(JourneyResponse::departureTime))
                .limit(10)
                .toList();
    }

    private void searchRecursive(
            Long currentStationId,
            Long targetStationId,
            LocalTime earliestDeparture,
            List<LegCandidate> candidates,
            List<LegCandidate> path,
            Set<Long> visitedStations,
            List<List<LegCandidate>> found
    ) {
        if (path.size() >= MAX_LEGS) {
            return;
        }

        visitedStations.add(currentStationId);
        for (LegCandidate candidate : candidates) {
            if (!candidate.fromStationId().equals(currentStationId)) {
                continue;
            }
            if (visitedStations.contains(candidate.toStationId())) {
                continue;
            }
            if (earliestDeparture != null && candidate.departureTime().isBefore(earliestDeparture.plusMinutes(MIN_TRANSFER_MINUTES))) {
                continue;
            }
            if (!path.isEmpty() && path.getLast().trainId().equals(candidate.trainId())) {
                continue;
            }

            path.add(candidate);
            if (candidate.toStationId().equals(targetStationId)) {
                found.add(List.copyOf(path));
            } else {
                searchRecursive(candidate.toStationId(), targetStationId, candidate.arrivalTime(), candidates, path, visitedStations, found);
            }
            path.remove(path.size() - 1);
        }
        visitedStations.remove(currentStationId);
    }

    private String normalizeSearchValue(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException(fieldName + " must not be blank");
        }
        return value.trim();
    }

    private void validateDifferentStations(String from, String to) {
        if (from.equalsIgnoreCase(to)) {
            throw new BadRequestException("Departure and arrival stations must be different");
        }
    }

    private List<LegCandidate> buildLegCandidates() {
        List<LegCandidate> candidates = new ArrayList<>();
        for (Train train : trainRepository.findAll()) {
            List<RouteStop> stops = train.getRoute().getStops();
            for (int i = 0; i < stops.size() - 1; i++) {
                for (int j = i + 1; j < stops.size(); j++) {
                    RouteStop from = stops.get(i);
                    RouteStop to = stops.get(j);
                    LocalTime departure = departureTimeAtStop(train, from);
                    LocalTime arrival = arrivalTimeAtStop(train, to);
                    candidates.add(new LegCandidate(
                            train.getId(),
                            train.getTrainNumber(),
                            from.getStation().getId(),
                            from.getStation().getName(),
                            to.getStation().getId(),
                            to.getStation().getName(),
                            departure,
                            arrival
                    ));
                }
            }
        }
        return candidates.stream()
                .sorted(Comparator.comparing(LegCandidate::departureTime))
                .toList();
    }

    private LocalTime departureTimeAtStop(Train train, RouteStop stop) {
        return train.getDepartureTime()
                .plusMinutes(stop.getDepartureMinutesFromStart())
                .plusMinutes(train.getDelayMinutes());
    }

    private LocalTime arrivalTimeAtStop(Train train, RouteStop stop) {
        return train.getDepartureTime()
                .plusMinutes(stop.getArrivalMinutesFromStart())
                .plusMinutes(train.getDelayMinutes());
    }

    private JourneyResponse toJourney(List<LegCandidate> path) {
        LegCandidate first = path.getFirst();
        LegCandidate last = path.getLast();
        List<String> changeovers = path.size() <= 1
                ? List.of()
                : path.stream()
                .limit(path.size() - 1L)
                .map(LegCandidate::toStationName)
                .toList();

        return new JourneyResponse(
                first.fromStationName(),
                last.toStationName(),
                first.departureTime(),
                last.arrivalTime(),
                formatDuration(Duration.between(first.departureTime(), last.arrivalTime())),
                path.size() - 1,
                changeovers,
                path.stream()
                        .map(leg -> new JourneyLegResponse(
                                leg.trainId(),
                                leg.trainNumber(),
                                leg.fromStationName(),
                                leg.toStationName(),
                                leg.departureTime(),
                                leg.arrivalTime()
                        ))
                        .toList()
        );
    }

    private String formatDuration(Duration duration) {
        if (duration.isNegative()) {
            duration = duration.plusDays(1);
        }
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();
        return hours + "h " + minutes + "m";
    }

    private record LegCandidate(
            Long trainId,
            String trainNumber,
            Long fromStationId,
            String fromStationName,
            Long toStationId,
            String toStationName,
            LocalTime departureTime,
            LocalTime arrivalTime
    ) {
    }
}
