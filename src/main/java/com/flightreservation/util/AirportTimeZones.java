package com.flightreservation.util;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;

public final class AirportTimeZones {
    private static final Map<String, ZoneId> ZONES = Map.of(
            "DFW", ZoneId.of("America/Chicago"),
            "ORD", ZoneId.of("America/Chicago"),
            "JFK", ZoneId.of("America/New_York"),
            "ATL", ZoneId.of("America/New_York"),
            "MIA", ZoneId.of("America/New_York"),
            "DEN", ZoneId.of("America/Denver"),
            "LAX", ZoneId.of("America/Los_Angeles"),
            "SFO", ZoneId.of("America/Los_Angeles"),
            "SEA", ZoneId.of("America/Los_Angeles"),
            "LHR", ZoneId.of("Europe/London")
    );

    private AirportTimeZones() {
    }

    public static ZoneId forAirport(String code) {
        return ZONES.getOrDefault(code, ZoneOffset.UTC);
    }
}
