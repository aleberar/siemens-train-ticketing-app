package com.group11.ticketing_app;

import com.group11.ticketing_app.dto.BookingRequest;
import com.group11.ticketing_app.dto.JourneyResponse;
import com.group11.ticketing_app.dto.RecommendationPriority;
import com.group11.ticketing_app.dto.RouteRecommendationResponse;
import com.group11.ticketing_app.dto.TrainRequest;
import com.group11.ticketing_app.exception.BadRequestException;
import com.group11.ticketing_app.exception.NoRouteFoundException;
import com.group11.ticketing_app.exception.OverbookingException;
import com.group11.ticketing_app.service.BookingService;
import com.group11.ticketing_app.service.DelayService;
import com.group11.ticketing_app.service.JourneySearchService;
import com.group11.ticketing_app.service.RouteRecommendationService;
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
    private final DelayService delayService;
    private final JourneySearchService journeySearchService;
    private final RouteRecommendationService routeRecommendationService;
    private final TrainService trainService;

    @Autowired
    TicketingBusinessRulesTests(
            BookingService bookingService,
            DelayService delayService,
            JourneySearchService journeySearchService,
            RouteRecommendationService routeRecommendationService,
            TrainService trainService
    ) {
        this.bookingService = bookingService;
        this.delayService = delayService;
        this.journeySearchService = journeySearchService;
        this.routeRecommendationService = routeRecommendationService;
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

    @Test
    void recommendsFastestJourney() {
        RouteRecommendationResponse recommendation = routeRecommendationService.recommend(
                "Bucharest",
                "Constanta",
                RecommendationPriority.FASTEST
        );

        assertThat(recommendation.selectedPriority()).isEqualTo(RecommendationPriority.FASTEST);
        assertThat(recommendation.recommendedJourney().totalDuration()).isEqualTo("2h 20m");
        assertThat(recommendation.comparedAlternativesCount()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void recommendsFewestChangesJourney() {
        RouteRecommendationResponse recommendation = routeRecommendationService.recommend(
                "Ploiesti",
                "Constanta",
                RecommendationPriority.FEWEST_CHANGES
        );

        assertThat(recommendation.selectedPriority()).isEqualTo(RecommendationPriority.FEWEST_CHANGES);
        assertThat(recommendation.recommendedJourney().changeovers()).isGreaterThanOrEqualTo(1);
        assertThat(recommendation.explanation()).contains("fewest train changes");
    }

    @Test
    void recommendsEarliestArrivalJourney() {
        RouteRecommendationResponse recommendation = routeRecommendationService.recommend(
                "Bucharest",
                "Constanta",
                RecommendationPriority.EARLIEST_ARRIVAL
        );

        assertThat(recommendation.selectedPriority()).isEqualTo(RecommendationPriority.EARLIEST_ARRIVAL);
        assertThat(recommendation.recommendedJourney().arrivalTime()).isEqualTo(LocalTime.of(12, 0));
        assertThat(recommendation.explanation()).contains("arrives earliest");
    }

    @Test
    void recommendsMostReliableJourneyAvoidingDelayedTrainsWhenPossible() {
        delayService.markDelayed(5L, 45, "Signal issue");

        RouteRecommendationResponse recommendation = routeRecommendationService.recommend(
                "Bucharest",
                "Constanta",
                RecommendationPriority.MOST_RELIABLE
        );

        assertThat(recommendation.selectedPriority()).isEqualTo(RecommendationPriority.MOST_RELIABLE);
        assertThat(recommendation.recommendedJourney().legs())
                .extracting(leg -> leg.trainId())
                .doesNotContain(5L);
        assertThat(recommendation.explanation()).contains("0 delayed train(s)");
    }

    @Test
    void recommendationPropagatesNoRouteFoundError() {
        assertThatThrownBy(() -> routeRecommendationService.recommend(
                "Constanta",
                "Timisoara",
                RecommendationPriority.FASTEST
        ))
                .isInstanceOf(NoRouteFoundException.class)
                .hasMessageContaining("No route found");
    }
}
