package com.test.sla.domain.service;

import com.test.sla.infrastructure.sla.DefaultSLACalculator;
import com.test.sla.domain.service.SLACalculator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SLACalculatorPrecisionTest {

    private final SLACalculator calculator = new DefaultSLACalculator();
    private static final ZoneId WARSAW_ZONE = ZoneId.of("Europe/Warsaw");

    private OffsetDateTime createWarsawTime(int year, int month, int day, int hour, int minute) {
        return ZonedDateTime.of(year, month, day, hour, minute, 0, 0, WARSAW_ZONE).toOffsetDateTime();
    }

    @Test
    void should_preserve_minutes_when_crossing_day_boundary() {
        // Thursday 10:30 + 7 hours
        // 10:30 -> 17:00 is 6.5 hours
        // Remaining 0.5 hours should be added to Friday 09:00 -> Friday 09:30
        OffsetDateTime createdAt = createWarsawTime(2023, 10, 12, 10, 30); // Thursday
        OffsetDateTime expected = createWarsawTime(2023, 10, 13, 9, 30); // Friday

        OffsetDateTime actual = calculator.calculateDueTime(createdAt, Duration.ofHours(7));

        assertEquals(expected, actual, "Minutes should be preserved when crossing day boundary");
    }
}
