# Train Ticketing Application

A Java Spring Boot REST API for booking train tickets, searching direct and multi-leg routes, and managing train operations through admin endpoints. The project is intentionally simple enough for an internship interview assignment, while still showing a clean layered architecture with controllers, services, repositories, DTOs, validation, exception handling, JPA relationships, and seeded demo data.

## Technologies Used

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- Maven
- H2 in-memory database
- Jakarta Bean Validation
- JUnit 5 / Spring Boot Test
- Console-based email simulation through an `EmailService` abstraction

## Main Features

- Book one or more tickets for a train.
- Prevent overbooking based on train capacity and existing bookings.
- Search direct train routes between stations.
- Search routes that require one or more train changes.
- Admin CRUD operations for stations, routes, and trains.
- View all bookings for a train.
- Mark a train as delayed with delay minutes and reason.
- Notify affected customers when a booked train is delayed.
- Use H2 for easy local testing without external database setup.

## How to Run Locally

From the project root:

```bash
./mvnw spring-boot:run
```

On Windows:

```bash
mvnw.cmd spring-boot:run
```

The application starts by default at:

```text
http://localhost:8081
```

Run tests:

```bash
mvnw.cmd test
```

## H2 Database Info

H2 console:

```text
http://localhost:8081/h2-console
```

Connection settings:

```text
JDBC URL: jdbc:h2:mem:ticketingdb
Username: sa
Password: leave empty
```

The database is recreated on every application start and populated by `DataInitializer`.

## Default Demo Data

Stations:

```text
BUC - Bucharest
PLO - Ploiesti
BRV - Brasov
SIB - Sibiu
CLJ - Cluj-Napoca
CTA - Constanta
CRA - Craiova
TIM - Timisoara
```

Trains:

```text
IR101 - Bucharest -> Ploiesti -> Brasov -> Sibiu -> Cluj-Napoca, departs 08:00, capacity 100
IR102 - Bucharest -> Ploiesti -> Brasov -> Sibiu -> Cluj-Napoca, departs 14:00, capacity 80
R201  - Bucharest -> Constanta, departs 09:30, capacity 60
IR301 - Bucharest -> Craiova -> Timisoara, departs 07:00, capacity 90
R401  - Brasov -> Bucharest -> Constanta, departs 12:20, capacity 50
```

## API Endpoints

Bookings:

```text
POST /api/bookings
```

Route search:

```text
GET /api/routes/search?from={stationName}&to={stationName}
GET /api/routes/recommend?from={stationName}&to={stationName}&priority={priority}
```

Supported recommendation priorities:

```text
FASTEST
FEWEST_CHANGES
EARLIEST_ARRIVAL
MOST_RELIABLE
```

Admin stations:

```text
GET    /api/admin/stations
GET    /api/admin/stations/{id}
POST   /api/admin/stations
PUT    /api/admin/stations/{id}
DELETE /api/admin/stations/{id}
```

Admin routes:

```text
GET    /api/admin/routes
GET    /api/admin/routes/{id}
POST   /api/admin/routes
PUT    /api/admin/routes/{id}
DELETE /api/admin/routes/{id}
```

Admin trains:

```text
GET    /api/admin/trains
GET    /api/admin/trains/{id}
POST   /api/admin/trains
PUT    /api/admin/trains/{id}
DELETE /api/admin/trains/{id}
GET    /api/admin/trains/{id}/bookings
PUT    /api/admin/trains/{id}/delay
```

## Example 1: Booking Tickets

Request:

```http
POST /api/bookings
Content-Type: application/json
```

```json
{
  "trainId": 1,
  "customerName": "Ana Popescu",
  "customerEmail": "ana@example.com",
  "numberOfTickets": 2
}
```

Response:

```json
{
  "bookingId": 1,
  "trainId": 1,
  "trainNumber": "IR101",
  "customerName": "Ana Popescu",
  "customerEmail": "ana@example.com",
  "numberOfTickets": 2,
  "remainingSeats": 98,
  "bookedAt": "2026-05-10T19:30:00"
}
```

Failed overbooking response:

```json
{
  "timestamp": "2026-05-10T19:30:00",
  "status": 400,
  "error": "Bad Request",
  "details": [
    "Cannot book 150 ticket(s). Only 98 seat(s) are available on train IR101."
  ]
}
```

## Example 2: Searching Direct Routes

Request:

```http
GET /api/routes/search?from=Bucharest&to=Cluj-Napoca
```

Response:

```json
[
  {
    "departureStation": "Bucharest",
    "arrivalStation": "Cluj-Napoca",
    "departureTime": "08:00:00",
    "arrivalTime": "16:00:00",
    "totalDuration": "8h 0m",
    "changeovers": 0,
    "changeoverStations": [],
    "legs": [
      {
        "trainId": 1,
        "trainNumber": "IR101",
        "departureStation": "Bucharest",
        "arrivalStation": "Cluj-Napoca",
        "departureTime": "08:00:00",
        "arrivalTime": "16:00:00"
      }
    ]
  }
]
```

## Example 3: Searching Routes With Changeover

Request:

```http
GET /api/routes/search?from=Ploiesti&to=Constanta
```

Response:

```json
[
  {
    "departureStation": "Ploiesti",
    "arrivalStation": "Constanta",
    "departureTime": "08:50:00",
    "arrivalTime": "17:50:00",
    "totalDuration": "9h 0m",
    "changeovers": 1,
    "changeoverStations": [
      "Brasov"
    ],
    "legs": [
      {
        "trainId": 1,
        "trainNumber": "IR101",
        "departureStation": "Ploiesti",
        "arrivalStation": "Brasov",
        "departureTime": "08:50:00",
        "arrivalTime": "11:00:00"
      },
      {
        "trainId": 5,
        "trainNumber": "R401",
        "departureStation": "Brasov",
        "arrivalStation": "Constanta",
        "departureTime": "12:20:00",
        "arrivalTime": "17:50:00"
      }
    ]
  }
]
```

## Example 4: Failed Route Search

Request:

```http
GET /api/routes/search?from=Constanta&to=Timisoara
```

Response:

```json
{
  "timestamp": "2026-05-10T19:30:00",
  "status": 404,
  "error": "Not Found",
  "details": [
    "No route found between Constanta and Timisoara"
  ]
}
```

## Problem 2 Optional - Smart Route Recommendation Engine

### Problem Definition

The mandatory route search can return multiple valid journeys between two stations. Some passengers may prefer the fastest option, while others may prefer fewer train changes, earlier arrival, or a journey that avoids delayed trains.

The Smart Route Recommendation Engine extends the mandatory train ticketing application by selecting one recommended journey from all valid search results based on a customer-selected priority.

### Why This Solution Is Useful

This feature makes the route search more practical for customers because it does not only list available journeys; it also helps choose the best option for a specific preference. It also demonstrates programmatic decision-making and scoring, which is useful in real booking systems where there are often multiple valid travel options.

### How The Algorithm Works

The recommendation endpoint reuses the existing `JourneySearchService`:

1. Find all valid journeys between the departure and arrival stations.
2. Compare the returned journeys using the selected priority.
3. Apply simple tie-breakers to keep results deterministic.
4. Return the recommended journey, the selected priority, a short explanation, and the number of compared alternatives.

The implementation is intentionally interview-friendly. It keeps the recommendation logic separate in `RouteRecommendationService` and does not change the existing `/api/routes/search` behavior.

### Supported Priorities

```text
FASTEST
```

Selects the journey with the lowest total travel duration.

```text
FEWEST_CHANGES
```

Selects the journey with the lowest number of train changes.

```text
EARLIEST_ARRIVAL
```

Selects the journey that arrives at the destination earliest.

```text
MOST_RELIABLE
```

Selects the journey with fewer delayed trains and lower total delay minutes.

### Endpoint

```http
GET /api/routes/recommend?from={stationName}&to={stationName}&priority={priority}
```

### Example: FASTEST

Request:

```http
GET /api/routes/recommend?from=Bucharest&to=Constanta&priority=FASTEST
```

Response:

```json
{
  "selectedPriority": "FASTEST",
  "recommendedJourney": {
    "departureStation": "Bucharest",
    "arrivalStation": "Constanta",
    "departureTime": "15:30:00",
    "arrivalTime": "17:50:00",
    "totalDuration": "2h 20m",
    "changeovers": 0,
    "changeoverStations": [],
    "legs": [
      {
        "trainId": 5,
        "trainNumber": "R401",
        "departureStation": "Bucharest",
        "arrivalStation": "Constanta",
        "departureTime": "15:30:00",
        "arrivalTime": "17:50:00"
      }
    ]
  },
  "explanation": "Selected because it has the shortest total travel duration: 2h 20m.",
  "comparedAlternativesCount": 3
}
```

### Example: FEWEST_CHANGES

Request:

```http
GET /api/routes/recommend?from=Ploiesti&to=Constanta&priority=FEWEST_CHANGES
```

Response:

```json
{
  "selectedPriority": "FEWEST_CHANGES",
  "recommendedJourney": {
    "departureStation": "Ploiesti",
    "arrivalStation": "Constanta",
    "departureTime": "08:50:00",
    "arrivalTime": "17:50:00",
    "totalDuration": "9h 0m",
    "changeovers": 1,
    "changeoverStations": [
      "Brasov"
    ],
    "legs": [
      {
        "trainId": 1,
        "trainNumber": "IR101",
        "departureStation": "Ploiesti",
        "arrivalStation": "Brasov",
        "departureTime": "08:50:00",
        "arrivalTime": "11:00:00"
      },
      {
        "trainId": 5,
        "trainNumber": "R401",
        "departureStation": "Brasov",
        "arrivalStation": "Constanta",
        "departureTime": "12:20:00",
        "arrivalTime": "17:50:00"
      }
    ]
  },
  "explanation": "Selected because it has the fewest train changes: 1.",
  "comparedAlternativesCount": 1
}
```

### Example: MOST_RELIABLE

Request:

```http
GET /api/routes/recommend?from=Bucharest&to=Constanta&priority=MOST_RELIABLE
```

Response:

```json
{
  "selectedPriority": "MOST_RELIABLE",
  "recommendedJourney": {
    "departureStation": "Bucharest",
    "arrivalStation": "Constanta",
    "departureTime": "15:30:00",
    "arrivalTime": "17:50:00",
    "totalDuration": "2h 20m",
    "changeovers": 0,
    "changeoverStations": [],
    "legs": [
      {
        "trainId": 5,
        "trainNumber": "R401",
        "departureStation": "Bucharest",
        "arrivalStation": "Constanta",
        "departureTime": "15:30:00",
        "arrivalTime": "17:50:00"
      }
    ]
  },
  "explanation": "Selected because it has 0 delayed train(s) and 0 total delay minute(s).",
  "comparedAlternativesCount": 3
}
```

If no route exists, this endpoint returns the same clear error style as the normal route search endpoint.

## Example 5: Admin Adding and Modifying Trains

Create train:

```http
POST /api/admin/trains
Content-Type: application/json
```

```json
{
  "trainNumber": "IR900",
  "routeId": 1,
  "departureTime": "18:30:00",
  "capacity": 120
}
```

Response:

```json
{
  "id": 6,
  "trainNumber": "IR900",
  "routeId": 1,
  "routeName": "Bucharest - Cluj",
  "departureTime": "18:30:00",
  "capacity": 120,
  "availableSeats": 120,
  "status": "ON_TIME",
  "delayMinutes": 0,
  "delayReason": null
}
```

Modify train:

```http
PUT /api/admin/trains/6
Content-Type: application/json
```

```json
{
  "trainNumber": "IR900",
  "routeId": 1,
  "departureTime": "19:00:00",
  "capacity": 140
}
```

Response:

```json
{
  "id": 6,
  "trainNumber": "IR900",
  "routeId": 1,
  "routeName": "Bucharest - Cluj",
  "departureTime": "19:00:00",
  "capacity": 140,
  "availableSeats": 140,
  "status": "ON_TIME",
  "delayMinutes": 0,
  "delayReason": null
}
```

## Example 6: Admin Viewing Bookings

Request:

```http
GET /api/admin/trains/1/bookings
```

Response:

```json
[
  {
    "bookingId": 1,
    "trainId": 1,
    "trainNumber": "IR101",
    "customerName": "Ana Popescu",
    "customerEmail": "ana@example.com",
    "numberOfTickets": 2,
    "remainingSeats": 98,
    "bookedAt": "2026-05-10T19:30:00"
  }
]
```

## Example 7: Admin Marking Train as Delayed

Request:

```http
PUT /api/admin/trains/1/delay
Content-Type: application/json
```

```json
{
  "delayMinutes": 20,
  "reason": "Technical issue"
}
```

Response:

```json
{
  "id": 1,
  "trainNumber": "IR101",
  "routeId": 1,
  "routeName": "Bucharest - Cluj",
  "departureTime": "08:00:00",
  "capacity": 100,
  "availableSeats": 98,
  "status": "DELAYED",
  "delayMinutes": 20,
  "delayReason": "Technical issue"
}
```

The application then finds all bookings for train `1` and logs one simulated email per affected customer.

## How Overbooking Is Prevented

Each `Train` has a fixed `capacity`. Each `Booking` stores the number of reserved tickets for one train.

When a booking request arrives, `BookingService` calculates:

```text
available seats = train capacity - sum(numberOfTickets for existing bookings on that train)
```

If the requested number of tickets is greater than the available seats, the booking is rejected with HTTP `400 Bad Request`. Otherwise, the booking is saved and the remaining seat count is returned in the response.

This implementation counts capacity per train, not per partial station segment. That is a deliberate simplification for interview clarity.

## How Email Notifications Are Simulated

The application uses an `EmailService` interface so the booking and delay logic do not depend on a real SMTP provider.

For local testing, `ConsoleEmailService` implements `EmailService` and writes email content to the application logs. This is used for:

- booking confirmation emails
- train delay notification emails

This keeps the project easy to run while still demonstrating how email sending would be integrated.

## Design Notes

The main domain model is:

- `Station`: a physical station with a name and code.
- `Route`: a named route containing ordered stops.
- `RouteStop`: connects a route to a station and stores stop order, arrival offset, and departure offset.
- `Train`: assigned to a route, with departure time, capacity, status, delay minutes, and delay reason.
- `Booking`: stores customer name, customer email, ticket count, booking time, and selected train.

Route search builds possible train segments from `Train -> Route -> RouteStop` and performs a simple graph search. It supports direct journeys and multi-leg journeys with train changes, using a minimum transfer time between legs.

## Possible Future Improvements

- Add authentication and role-based authorization for admin endpoints.
- Use a real SMTP provider for email sending.
- Store individual seats and seat numbers.
- Prevent overbooking by route segment instead of whole train.
- Add travel dates and recurring schedules.
- Add pagination for admin booking views.
- Add integration tests for all REST endpoints.
- Add OpenAPI/Swagger documentation.
- Add a simple frontend for customers and admins.
