package com.flightreservation.service;

import com.flightreservation.config.BookingProperties;
import com.flightreservation.dto.response.FlightDetailsResponseDTO;
import com.flightreservation.exception.customexceptions.FlightNotFoundException;
import com.flightreservation.util.AirportTimeZones;
import com.flightreservation.dto.response.FlightSummaryResponseDTO;
import com.flightreservation.dto.response.PageResponseDTO;
import com.flightreservation.entity.Flight;
import com.flightreservation.enums.FlightStatus;
import com.flightreservation.mapper.FlightMapper;
import com.flightreservation.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
@Service
public class FlightService {
    private final FlightRepository repo;
    private final FlightMapper mapper;
    private final BookingProperties bookingProperties;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("basePrice", "departureDateTime");

    private void validateSort(Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!ALLOWED_SORT_FIELDS.contains(order.getProperty())) {
                throw new IllegalArgumentException(
                        "Sorting is only allowed by: basePrice, departureDateTime");
            }
        }
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<FlightSummaryResponseDTO> searchFlights(String from, String to, LocalDate date, Pageable pageable){

        String cleanedTo = to.strip().toUpperCase();
        String cleanedFrom = from.strip().toUpperCase();

        if(cleanedTo.equals(cleanedFrom)){
            throw new IllegalArgumentException("Departure and arrival airports must be different.");
        }

        validateSort(pageable);

        // Get departure airport timezone
        ZoneId departureZone = AirportTimeZones.forAirport(cleanedFrom);

        // Calculate date boundaries
        ZonedDateTime start = date.atStartOfDay(departureZone);
        ZonedDateTime end = date.plusDays(1).atStartOfDay(departureZone);
        ZonedDateTime bookingCutoff = ZonedDateTime.now(departureZone)
                .plusMinutes(bookingProperties.cutoffMinutes());

        Page<Flight> flights = repo.searchAvailableFlights(
                cleanedFrom,
                cleanedTo,
                start,
                end,
                bookingCutoff,
                List.of(FlightStatus.SCHEDULED, FlightStatus.DELAYED),
                1,
                pageable
        );
        Page<FlightSummaryResponseDTO> flightDTOs =
                flights.map(mapper::toFlightSummary);

        return PageResponseDTO.<FlightSummaryResponseDTO>builder()
                .content(flightDTOs.getContent())
                .page(flightDTOs.getNumber())
                .size(flightDTOs.getSize())
                .totalElements(flightDTOs.getTotalElements())
                .totalPages(flightDTOs.getTotalPages())
                .build();
    }

    @Transactional(readOnly = true)
    public FlightDetailsResponseDTO getFlightDetails(Long flightId){
        Flight flight = repo.findById(flightId).orElseThrow(
                () -> new FlightNotFoundException(flightId)
        );
         return mapper.toFlightDetails(flight);
    }
}
