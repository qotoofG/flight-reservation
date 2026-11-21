
package com.flightreservation.config;

import com.flightreservation.entity.Flight;
import com.flightreservation.enums.FlightStatus;
import com.flightreservation.repository.FlightRepository;
import com.flightreservation.util.AirportTimeZones;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class FlightDataSeeder implements CommandLineRunner {

    private final FlightRepository repo;

    @Override
    public void run(String... args) throws Exception {

        List<Flight> flights = List.of(

                // DFW -> JFK
                buildFlight("AA100", "American Airlines", "DFW", "JFK",
                        ZonedDateTime.of(2027, 1, 15, 7, 30, 0, 0,
                                AirportTimeZones.forAirport("DFW")),
                        ZonedDateTime.of(2027, 1, 15, 11, 15, 0, 0,
                                AirportTimeZones.forAirport("JFK")),
                        "289.00", 180, FlightStatus.SCHEDULED),
                buildFlight("AA105", "American Airlines", "DFW", "JFK",
                        ZonedDateTime.of(2026, 11, 15, 7, 30, 0, 0,
                                AirportTimeZones.forAirport("DFW")),
                        ZonedDateTime.of(2026, 11, 15, 11, 15, 0, 0,
                                AirportTimeZones.forAirport("JFK")),
                        "289.00", 180, FlightStatus.SCHEDULED),

                buildFlight("AA102", "American Airlines", "DFW", "JFK",
                        ZonedDateTime.of(2027, 1, 15, 12, 15, 0, 0,
                                AirportTimeZones.forAirport("DFW")),
                        ZonedDateTime.of(2027, 1, 15, 16, 0, 0, 0,
                                AirportTimeZones.forAirport("JFK")),
                        "329.00", 180, FlightStatus.DELAYED),
                buildFlight("AA108", "American Airlines", "DFW", "JFK",
                        ZonedDateTime.of(2026, 11, 15, 12, 15, 0, 0,
                                AirportTimeZones.forAirport("DFW")),
                        ZonedDateTime.of(2026, 11, 15, 16, 0, 0, 0,
                                AirportTimeZones.forAirport("JFK")),
                        "329.00", 180, FlightStatus.DELAYED),

                buildFlight("AA104", "American Airlines", "DFW", "JFK",
                        ZonedDateTime.of(2027, 1, 15, 18, 45, 0, 0,
                                AirportTimeZones.forAirport("DFW")),
                        ZonedDateTime.of(2027, 1, 15, 22, 30, 0, 0,
                                AirportTimeZones.forAirport("JFK")),
                        "249.00", 180, FlightStatus.SCHEDULED),

                buildFlight("AA106", "American Airlines", "DFW", "JFK",
                        ZonedDateTime.of(2027, 1, 16, 9, 0, 0, 0,
                                AirportTimeZones.forAirport("DFW")),
                        ZonedDateTime.of(2027, 1, 16, 12, 45, 0, 0,
                                AirportTimeZones.forAirport("JFK")),
                        "310.00", 180, FlightStatus.SCHEDULED),

                // DFW -> LAX
                buildFlight("AA200", "American Airlines", "DFW", "LAX",
                        ZonedDateTime.of(2027, 1, 15, 9, 0, 0, 0,
                                AirportTimeZones.forAirport("DFW")),
                        ZonedDateTime.of(2027, 1, 15, 11, 15, 0, 0,
                                AirportTimeZones.forAirport("LAX")),
                        "199.00", 160, FlightStatus.SCHEDULED),

                buildFlight("AA202", "American Airlines", "DFW", "LAX",
                        ZonedDateTime.of(2027, 1, 16, 15, 0, 0, 0,
                                AirportTimeZones.forAirport("DFW")),
                        ZonedDateTime.of(2027, 1, 16, 17, 15, 0, 0,
                                AirportTimeZones.forAirport("LAX")),
                        "225.00", 160, FlightStatus.SCHEDULED),

                // DFW -> ORD
                buildFlight("UA300", "United Airlines", "DFW", "ORD",
                        ZonedDateTime.of(2027, 1, 15, 14, 0, 0, 0,
                                AirportTimeZones.forAirport("DFW")),
                        ZonedDateTime.of(2027, 1, 15, 16, 30, 0, 0,
                                AirportTimeZones.forAirport("ORD")),
                        "175.00", 150, FlightStatus.SCHEDULED),

                buildFlight("UA302", "United Airlines", "DFW", "ORD",
                        ZonedDateTime.of(2027, 1, 16, 8, 0, 0, 0,
                                AirportTimeZones.forAirport("DFW")),
                        ZonedDateTime.of(2027, 1, 16, 10, 30, 0, 0,
                                AirportTimeZones.forAirport("ORD")),
                        "190.00", 150, FlightStatus.CANCELLED),
                buildFlight("UA305", "United Airlines", "DFW", "ORD",
                        ZonedDateTime.of(2026, 11, 16, 8, 0, 0, 0,
                                AirportTimeZones.forAirport("DFW")),
                        ZonedDateTime.of(2026, 11, 16, 10, 30, 0, 0,
                                AirportTimeZones.forAirport("ORD")),
                        "190.00", 150, FlightStatus.CANCELLED),

                // JFK -> DFW
                buildFlight("AA400", "American Airlines", "JFK", "DFW",
                        ZonedDateTime.of(2027, 1, 15, 10, 0, 0, 0,
                                AirportTimeZones.forAirport("JFK")),
                        ZonedDateTime.of(2027, 1, 15, 12, 45, 0, 0,
                                AirportTimeZones.forAirport("DFW")),
                        "275.00", 180, FlightStatus.SCHEDULED),

                // LAX -> DFW
                buildFlight("AA500", "American Airlines", "LAX", "DFW",
                        ZonedDateTime.of(2027, 1, 15, 12, 0, 0, 0,
                                AirportTimeZones.forAirport("LAX")),
                        ZonedDateTime.of(2027, 1, 15, 17, 0, 0, 0,
                                AirportTimeZones.forAirport("DFW")),
                        "210.00", 160, FlightStatus.SCHEDULED),

                // ATL -> DEN
                buildFlight("DL600", "Delta Airlines", "ATL", "DEN",
                        ZonedDateTime.of(2027, 1, 15, 8, 0, 0, 0,
                                AirportTimeZones.forAirport("ATL")),
                        ZonedDateTime.of(2027, 1, 15, 9, 30, 0, 0,
                                AirportTimeZones.forAirport("DEN")),
                        "240.00", 140, FlightStatus.DELAYED),

                // DEN -> DFW
                buildFlight("UA700", "United Airlines", "DEN", "DFW",
                        ZonedDateTime.of(2027, 1, 16, 13, 0, 0, 0,
                                AirportTimeZones.forAirport("DEN")),
                        ZonedDateTime.of(2027, 1, 16, 16, 30, 0, 0,
                                AirportTimeZones.forAirport("DFW")),
                        "185.00", 150, FlightStatus.SCHEDULED)
        );

        for (Flight flight : flights) {

            boolean exists = repo.existsByFlightNumberAndDepartureDateTime(
                    flight.getFlightNumber(),
                    flight.getDepartureDateTime()
            );

            if (!exists) {
                repo.save(flight);
            }
        }
    }

    private Flight buildFlight(
            String flightNumber,
            String airline,
            String from,
            String to,
            ZonedDateTime departure,
            ZonedDateTime arrival,
            String price,
            int capacity,
            FlightStatus status
    ) {

        Flight flight = Flight.builder()
                .flightNumber(flightNumber)
                .airline(airline)
                .departureAirportCode(from)
                .arrivalAirportCode(to)
                .departureDateTime(departure)
                .arrivalDateTime(arrival)
                .basePrice(new BigDecimal(price))
                .capacity(capacity)
                .build();

        flight.setFlightStatus(status);

        return flight;
    }
}
