package edu.najah.model;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

public class DateRangeTest {

    @Test
    public void testGetNights() {
        LocalDate checkIn = LocalDate.of(2026, 5, 10);
        LocalDate checkOut = LocalDate.of(2026, 5, 14);
        DateRange range = new DateRange(checkIn, checkOut);
        assertEquals(4, range.getNights());
    }

    @Test
    public void testCheckOutBeforeCheckInThrowsException() {
        LocalDate checkIn = LocalDate.of(2026, 5, 10);
        LocalDate checkOut = LocalDate.of(2026, 5, 8);
        assertThrows(IllegalArgumentException.class, () -> {
            new DateRange(checkIn, checkOut);
        });
    }

    @Test
    public void testSameDayCheckInAndOutThrowsException() {
        LocalDate day = LocalDate.of(2026, 5, 10);
        assertThrows(IllegalArgumentException.class, () -> {
            new DateRange(day, day);
        });
    }

    @Test
    public void testOverlappingRanges() {
        DateRange first = new DateRange(LocalDate.of(2026, 5, 10), LocalDate.of(2026, 5, 15));
        DateRange second = new DateRange(LocalDate.of(2026, 5, 13), LocalDate.of(2026, 5, 18));
        assertTrue(first.overlaps(second));
    }

    @Test
    public void testNonOverlappingBackToBackRanges() {
        DateRange first = new DateRange(LocalDate.of(2026, 5, 10), LocalDate.of(2026, 5, 15));
        DateRange second = new DateRange(LocalDate.of(2026, 5, 15), LocalDate.of(2026, 5, 18));
        assertFalse(first.overlaps(second));
    }
}