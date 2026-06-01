package com.booking.util;

import com.booking.exception.InvalidRequestException;

import java.time.ZoneId;

public final class TimezoneUtil {

    private TimezoneUtil() {}


    public static ZoneId parseOrThrow(String zoneId) {
        if (zoneId == null || zoneId.isBlank()) {
            throw new InvalidRequestException("Timezone is required");
        }
        try {
            return ZoneId.of(zoneId);
        } catch (java.time.DateTimeException e) {
            throw new InvalidRequestException("Invalid timezone: '" + zoneId + "'. Use an IANA id like 'Asia/Kolkata'.");
        }
    }
}
