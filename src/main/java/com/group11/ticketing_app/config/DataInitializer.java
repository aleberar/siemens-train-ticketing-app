package com.group11.ticketing_app.config;

import com.group11.ticketing_app.entity.Route;
import com.group11.ticketing_app.entity.RouteStop;
import com.group11.ticketing_app.entity.Station;
import com.group11.ticketing_app.entity.Train;
import com.group11.ticketing_app.repository.RouteRepository;
import com.group11.ticketing_app.repository.StationRepository;
import com.group11.ticketing_app.repository.TrainRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.Map;

@Component
public class DataInitializer implements CommandLineRunner {

    private final StationRepository stationRepository;
    private final RouteRepository routeRepository;
    private final TrainRepository trainRepository;

    public DataInitializer(StationRepository stationRepository, RouteRepository routeRepository, TrainRepository trainRepository) {
        this.stationRepository = stationRepository;
        this.routeRepository = routeRepository;
        this.trainRepository = trainRepository;
    }

    @Override
    public void run(String... args) {
        if (stationRepository.count() > 0) {
            return;
        }

        Map<String, Station> stations = Map.of(
                "BUC", stationRepository.save(new Station("Bucharest", "BUC")),
                "PLO", stationRepository.save(new Station("Ploiesti", "PLO")),
                "BRV", stationRepository.save(new Station("Brasov", "BRV")),
                "SIB", stationRepository.save(new Station("Sibiu", "SIB")),
                "CLJ", stationRepository.save(new Station("Cluj-Napoca", "CLJ")),
                "CTA", stationRepository.save(new Station("Constanta", "CTA")),
                "CRA", stationRepository.save(new Station("Craiova", "CRA")),
                "TIM", stationRepository.save(new Station("Timisoara", "TIM"))
        );

        Route bucharestCluj = route("Bucharest - Cluj",
                stop(stations.get("BUC"), 1, 0, 0),
                stop(stations.get("PLO"), 2, 45, 50),
                stop(stations.get("BRV"), 3, 180, 190),
                stop(stations.get("SIB"), 4, 300, 305),
                stop(stations.get("CLJ"), 5, 480, 480)
        );
        Route bucharestConstanta = route("Bucharest - Constanta",
                stop(stations.get("BUC"), 1, 0, 0),
                stop(stations.get("CTA"), 2, 150, 150)
        );
        Route bucharestTimisoara = route("Bucharest - Timisoara",
                stop(stations.get("BUC"), 1, 0, 0),
                stop(stations.get("CRA"), 2, 180, 190),
                stop(stations.get("TIM"), 3, 540, 540)
        );
        Route brasovConstanta = route("Brasov - Constanta",
                stop(stations.get("BRV"), 1, 0, 0),
                stop(stations.get("BUC"), 2, 180, 190),
                stop(stations.get("CTA"), 3, 330, 330)
        );

        routeRepository.save(bucharestCluj);
        routeRepository.save(bucharestConstanta);
        routeRepository.save(bucharestTimisoara);
        routeRepository.save(brasovConstanta);

        trainRepository.save(new Train("IR101", bucharestCluj, LocalTime.of(8, 0), 100));
        trainRepository.save(new Train("IR102", bucharestCluj, LocalTime.of(14, 0), 80));
        trainRepository.save(new Train("R201", bucharestConstanta, LocalTime.of(9, 30), 60));
        trainRepository.save(new Train("IR301", bucharestTimisoara, LocalTime.of(7, 0), 90));
        trainRepository.save(new Train("R401", brasovConstanta, LocalTime.of(12, 20), 50));
    }

    private Route route(String name, RouteStop... stops) {
        Route route = new Route(name);
        for (RouteStop stop : stops) {
            route.addStop(stop);
        }
        return route;
    }

    private RouteStop stop(Station station, int order, int arrivalMinutesFromStart, int departureMinutesFromStart) {
        return new RouteStop(station, order, arrivalMinutesFromStart, departureMinutesFromStart);
    }
}
