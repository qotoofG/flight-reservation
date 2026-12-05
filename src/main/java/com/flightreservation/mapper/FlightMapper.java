package com.flightreservation.mapper;

import com.flightreservation.dto.request.CreateFlightRequestDTO;
import com.flightreservation.dto.response.FlightBookingDTO;
import com.flightreservation.dto.response.FlightDetailsResponseDTO;
import com.flightreservation.dto.response.FlightResponseDTO;
import com.flightreservation.dto.response.FlightSummaryResponseDTO;
import com.flightreservation.entity.Flight;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class FlightMapper {

    public FlightSummaryResponseDTO toFlightSummary(Flight flight, BigDecimal effectiveBasePrice){
        return FlightSummaryResponseDTO.builder()
                .flightId(flight.getId())
                .flightNumber(flight.getFlightNumber())
                .airline(flight.getAirline())
                .departureAirportCode(flight.getDepartureAirportCode())
                .arrivalAirportCode(flight.getArrivalAirportCode())
                .departureDateTime(flight.getDepartureDateTime())
                .arrivalDateTime(flight.getArrivalDateTime())
                .effectiveBasePrice(effectiveBasePrice)
                .availableSeats(flight.getAvailableSeats())
                .flightStatus(flight.getFlightStatus())
                .build();
    }

    public FlightDetailsResponseDTO toFlightDetails(Flight flight, BigDecimal effectiveBasePrice){
        return FlightDetailsResponseDTO.builder()
                .flightId(flight.getId())
                .flightNumber(flight.getFlightNumber())
                .airline(flight.getAirline())
                .departureAirportCode(flight.getDepartureAirportCode())
                .arrivalAirportCode(flight.getArrivalAirportCode())
                .departureDateTime(flight.getDepartureDateTime())
                .arrivalDateTime(flight.getArrivalDateTime())
                .effectiveBasePrice(effectiveBasePrice)
                .availableSeats(flight.getAvailableSeats())
                .flightStatus(flight.getFlightStatus())
                .capacity(flight.getCapacity())
                .build();
    }

    public FlightBookingDTO toFlightBooking(Flight flight){
        return FlightBookingDTO.builder()
                .flightId(flight.getId())
                .flightNumber(flight.getFlightNumber())
                .airline(flight.getAirline())
                .departureAirportCode(flight.getDepartureAirportCode())
                .arrivalAirportCode(flight.getArrivalAirportCode())
                .departureDateTime(flight.getDepartureDateTime())
                .arrivalDateTime(flight.getArrivalDateTime())
                .flightStatus(flight.getFlightStatus())
                .build();
    }

    public FlightResponseDTO toFlightResponse(Flight flight,String message){
        return FlightResponseDTO.builder()
                .flightId(flight.getId())
                .flightNumber(flight.getFlightNumber())
                .airline(flight.getAirline())
                .departureAirportCode(flight.getDepartureAirportCode())
                .arrivalAirportCode(flight.getArrivalAirportCode())
                .departureDateTime(flight.getDepartureDateTime())
                .arrivalDateTime(flight.getArrivalDateTime())
                .basePrice(flight.getBasePrice())
                .availableSeats(flight.getAvailableSeats())
                .flightStatus(flight.getFlightStatus())
                .capacity(flight.getCapacity())
                .message(message)
                .build();
    }

    public Flight toEntity(CreateFlightRequestDTO dto, String flightNumber,
                           String airline, String from, String to) {
        return Flight.builder()
                .flightNumber(flightNumber)
                .airline(airline)
                .departureAirportCode(from)
                .arrivalAirportCode(to)
                .departureDateTime(dto.getDepartureDateTime())
                .arrivalDateTime(dto.getArrivalDateTime())
                .basePrice(dto.getBasePrice())
                .capacity(dto.getCapacity())
                .build();
    }
}
