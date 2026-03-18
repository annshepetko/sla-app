package com.test.sla.infrastructure.sla;

import com.test.sla.domain.service.SLACalculator;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.LocalTime;

/**
 * Default domain service to calculate SLA due time strictly within business hours.
 */
@Service
public class DefaultSLACalculator implements SLACalculator {
    private static final ZoneId WARSAW_ZONE = ZoneId.of("Europe/Warsaw");
    private static final LocalTime START_OF_BUSINESS = LocalTime.of(9, 0);
    private static final LocalTime END_OF_BUSINESS = LocalTime.of(17, 0);

    /**
     * Calculates the due date for a given ticket.
     * @param createdAt Creation time of the ticket
     * @param slaDuration Total business time allowed for the SLA
     * @return The exact DueAt timestamp
     */
    @Override
    public OffsetDateTime calculateDueTime(OffsetDateTime createdAt, Duration slaDuration) {
        if (slaDuration.isNegative()) {
            throw new IllegalArgumentException("SLA duration cannot be negative");
        }

        ZonedDateTime current = createdAt.atZoneSameInstant(WARSAW_ZONE);
        current = normalizeBusinessTime(current);

        long remainingMinutes = slaDuration.toMinutes();

        while (remainingMinutes > 0) {
            ZonedDateTime endOfToday = current.with(END_OF_BUSINESS);
            long minutesLeftToday = java.time.Duration.between(current, endOfToday).toMinutes();

            if (minutesLeftToday < 0) { // If current is already past END_OF_BUSINESS for today
                current = moveToNextBusinessDayMorning(current);
                continue;
            }

            if (remainingMinutes <= minutesLeftToday) {
                current = current.plusMinutes(remainingMinutes);
                break;
            } else {
                remainingMinutes -= minutesLeftToday;
                current = moveToNextBusinessDayMorning(current);
            }
        }

        return current.toOffsetDateTime();
    }

    private ZonedDateTime normalizeBusinessTime(ZonedDateTime time) {
        if (isWeekend(time.getDayOfWeek())) {
            return moveToNextBusinessDayMorning(time);
        }

        LocalTime localTime = time.toLocalTime();
        if (localTime.isBefore(START_OF_BUSINESS)) {
            return time.with(START_OF_BUSINESS);
        } else if (!localTime.isBefore(END_OF_BUSINESS)) {
            return moveToNextBusinessDayMorning(time);
        }

        return time; 
    }

    private ZonedDateTime moveToNextBusinessDayMorning(ZonedDateTime time) {
        ZonedDateTime nextDay = time.plusDays(1).with(START_OF_BUSINESS);
        while (isWeekend(nextDay.getDayOfWeek())) {
            nextDay = nextDay.plusDays(1);
        }
        return nextDay;
    }

    private boolean isWeekend(DayOfWeek dayOfWeek) {
        return dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
    }
}
