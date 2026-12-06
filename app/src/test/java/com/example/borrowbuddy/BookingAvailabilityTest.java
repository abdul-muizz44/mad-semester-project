package com.example.borrowbuddy;

import com.example.borrowbuddy.marketplace.BookingRepository;

import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BookingAvailabilityTest {
    private final Map<String, String> reservations =
            Collections.singletonMap("booking", "2026-12-08/2026-12-10");

    @Test
    public void rentalDatesIncludeBothEndpoints() {
        assertTrue(BookingRepository.overlaps(reservations, "2026-12-07", "2026-12-08"));
        assertTrue(BookingRepository.overlaps(reservations, "2026-12-10", "2026-12-12"));
        assertTrue(BookingRepository.overlaps(reservations, "2026-12-09", "2026-12-09"));
    }

    @Test
    public void datesOutsideTheReservationRemainAvailable() {
        assertFalse(BookingRepository.overlaps(reservations, "2026-12-07", "2026-12-07"));
        assertFalse(BookingRepository.overlaps(reservations, "2026-12-11", "2026-12-11"));
        assertFalse(BookingRepository.overlaps(Collections.emptyMap(), "2026-12-08", "2026-12-10"));
    }
}
