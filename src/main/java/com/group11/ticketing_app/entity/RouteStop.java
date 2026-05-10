package com.group11.ticketing_app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "route_stops")
public class RouteStop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "station_id", nullable = false)
    private Station station;

    @Column(nullable = false)
    private int stopOrder;

    @Column(nullable = false)
    private int arrivalMinutesFromStart;

    @Column(nullable = false)
    private int departureMinutesFromStart;

    protected RouteStop() {
    }

    public RouteStop(Station station, int stopOrder, int arrivalMinutesFromStart, int departureMinutesFromStart) {
        this.station = station;
        this.stopOrder = stopOrder;
        this.arrivalMinutesFromStart = arrivalMinutesFromStart;
        this.departureMinutesFromStart = departureMinutesFromStart;
    }

    public Long getId() {
        return id;
    }

    public Route getRoute() {
        return route;
    }

    public void setRoute(Route route) {
        this.route = route;
    }

    public Station getStation() {
        return station;
    }

    public int getStopOrder() {
        return stopOrder;
    }

    public int getArrivalMinutesFromStart() {
        return arrivalMinutesFromStart;
    }

    public int getDepartureMinutesFromStart() {
        return departureMinutesFromStart;
    }
}
