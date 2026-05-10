package com.group11.ticketing_app;

import com.group11.ticketing_app.dto.BookingRequest;
import com.group11.ticketing_app.dto.JourneyResponse;
import com.group11.ticketing_app.dto.TrainRequest;
import com.group11.ticketing_app.exception.BadRequestException;
import com.group11.ticketing_app.exception.NoRouteFoundException;
import com.group11.ticketing_app.exception.OverbookingException;
import com.group11.ticketing_app.service.BookingService;
import com.group11.ticketing_app.service.JourneySearchService;
import com.group11.ticketing_app.service.TrainService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class TicketingBusinessRulesTests {

    private final BookingService bookingService;
    private final JourneySearchService journeySearchService;
    private final TrainService trainService;

    @Autowired
    TicketingBusinessRulesTests(
            BookingService bookingService,
            JourneySearchService journeySearchService,
            TrainService trainService
    ) {
        this.bookingService = bookingService;
        this.journeySearchService = journeySearchService;
        this.trainService = trainService;
    }

    @Test
    void preventsOverbooking() {
        bookingService.book(new BookingRequest(1L, "Ana Popescu", "ana@example.com", 100));

        assertThatThrownBy(() -> bookingService.book(new BookingRequest(1L, "Mihai Popescu", "mihai@example.com", 1)))
                .isInstanceOf(OverbookingException.class)
                .hasMessageContaining("Only 0 seat(s) are available");
    }

    @Test
    void preventsReducingTrainCapacityBelowBookedSeats() {
        bookingService.book(new BookingRequest(1L, "Ana Popescu", "ana@example.com", 2));

        assertThatThrownBy(() -> trainService.update(1L, new TrainRequest("IR101", 1L, LocalTime.of(8, 0), 1)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already has 2 booked seat(s)");
    }

    @Test
    void findsDirectRouteByStationName() {
        List<JourneyResponse> journeys = journeySearchService.searchByStationName("Bucharest", "Cluj-Napoca");

        assertThat(journeys).isNotEmpty();
        JourneyResponse firstJourney = journeys.getFirst();
        assertThat(firstJourney.changeovers()).isZero();
        assertThat(firstJourney.changeoverStations()).isEmpty();
        assertThat(firstJourney.legs()).hasSize(1);
        assertThat(firstJourney.legs().getFirst().departureStation()).isEqualTo("Bucharest");
        assertThat(firstJourney.legs().getFirst().arrivalStation()).isEqualTo("Cluj-Napoca");
    }

    @Test
    void findsRouteWithChangeoverByStationName() {
        List<JourneyResponse> journeys = journeySearchService.searchByStationName("Ploiesti", "Constanta");

        assertThat(journeys).anySatisfy(journey -> {
            assertThat(journey.changeovers()).isGreaterThanOrEqualTo(1);
            assertThat(journey.changeoverStations()).contains("Brasov");
        });
    }

    @Test
    void doesNotReportSameTrainContinuationAsChangeover() {
        List<JourneyResponse> journeys = journeySearchService.searchByStationName("Bucharest", "Cluj-Napoca");

        assertThat(journeys).noneSatisfy(journey -> {
            assertThat(journey.legs()).hasSizeGreaterThan(1);
            assertThat(journey.legs().stream().map(leg -> leg.trainId()).distinct().count()).isEqualTo(1);
        });
    }

    @Test
    void rejectsSameDepartureAndArrivalStation() {
        assertThatThrownBy(() -> journeySearchService.searchByStationName("Bucharest", "Bucharest"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("must be different");
    }
}
