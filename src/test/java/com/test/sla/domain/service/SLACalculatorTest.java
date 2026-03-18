package com.test.sla.domain.service;

import com.test.sla.infrastructure.sla.DefaultSLACalculator;
import com.test.sla.domain.service.SLACalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SLACalculatorTest {

    private SLACalculator calculator;
    private static final ZoneId WARSAW_ZONE = ZoneId.of("Europe/Warsaw");

    @BeforeEach
    void setUp() {
        calculator = new DefaultSLACalculator();
    }

    private OffsetDateTime createWarsawTime(int year, int month, int day, int hour, int minute) {
        return ZonedDateTime.of(year, month, day, hour, minute, 0, 0, WARSAW_ZONE).toOffsetDateTime();
    }

    @Test
    void during_working_hours_simple_addition() {
        // Thursday 10:00 + 4 hours -> Thursday 14:00
        OffsetDateTime createdAt = createWarsawTime(2023, 10, 12, 10, 0); // Thursday
        OffsetDateTime expected = createWarsawTime(2023, 10, 12, 14, 0);

        OffsetDateTime actual = calculator.calculateDueTime(createdAt, Duration.ofHours(4));

        assertEquals(expected, actual);
    }

    @Test
    void crossing_day_boundary() {
        // Thursday 15:00 + 4 hours -> Friday 11:00 (2 hours on Thursday, 2 on Friday)
        OffsetDateTime createdAt = createWarsawTime(2023, 10, 12, 15, 0); // Thursday
        OffsetDateTime expected = createWarsawTime(2023, 10, 13, 11, 0); // Friday

        OffsetDateTime actual = calculator.calculateDueTime(createdAt, Duration.ofHours(4));

        assertEquals(expected, actual);
    }
    
    @Test
    void exact_day_boundary() {
        // Thursday 13:00 + 4 hours -> Thursday 17:00
        OffsetDateTime createdAt = createWarsawTime(2023, 10, 12, 13, 0); // Thursday
        OffsetDateTime expected = createWarsawTime(2023, 10, 12, 17, 0); 

        OffsetDateTime actual = calculator.calculateDueTime(createdAt, Duration.ofHours(4));

        assertEquals(expected, actual);
    }

    @Test
    void weekend_case() {
        // Friday 15:00 + 8 hours -> Monday 15:00 (2h Friday + 6h Monday)
        OffsetDateTime createdAt = createWarsawTime(2023, 10, 13, 15, 0); // Friday
        OffsetDateTime expected = createWarsawTime(2023, 10, 16, 15, 0); // Monday

        OffsetDateTime actual = calculator.calculateDueTime(createdAt, Duration.ofHours(8));

        assertEquals(expected, actual);
    }

    @Test
    void created_outside_working_hours_weekend() {
        // Saturday 10:00 + 4 hours -> Monday 13:00 (starts at 09:00 Monday)
        OffsetDateTime createdAt = createWarsawTime(2023, 10, 14, 10, 0); // Saturday
        OffsetDateTime expected = createWarsawTime(2023, 10, 16, 13, 0); // Monday

        OffsetDateTime actual = calculator.calculateDueTime(createdAt, Duration.ofHours(4));

        assertEquals(expected, actual);
    }

    @Test
    void created_outside_working_hours_evening() {
        // Monday 20:00 + 4 hours -> Tuesday 13:00 (starts at 09:00 Tuesday)
        OffsetDateTime createdAt = createWarsawTime(2023, 10, 16, 20, 0); // Monday
        OffsetDateTime expected = createWarsawTime(2023, 10, 17, 13, 0); // Tuesday

        OffsetDateTime actual = calculator.calculateDueTime(createdAt, Duration.ofHours(4));

        assertEquals(expected, actual);
    }
    
    @Test
    void created_outside_working_hours_morning() {
        // Tuesday 07:00 + 2 hours -> Tuesday 11:00 (starts at 09:00)
        OffsetDateTime createdAt = createWarsawTime(2023, 10, 17, 7, 0); // Tuesday
        OffsetDateTime expected = createWarsawTime(2023, 10, 17, 11, 0); 

        OffsetDateTime actual = calculator.calculateDueTime(createdAt, Duration.ofHours(2));

        assertEquals(expected, actual);
    }
    
    @Test
    void long_sla_multiple_weeks() {
        // Monday 09:00 + 120 hours (15 business days) -> Friday 17:00 of the 3rd week
        OffsetDateTime createdAt = createWarsawTime(2023, 10, 16, 9, 0); 
        OffsetDateTime expected = createWarsawTime(2023, 11, 3, 17, 0); 

        OffsetDateTime actual = calculator.calculateDueTime(createdAt, Duration.ofHours(120));

        assertEquals(expected, actual);
    }
}
