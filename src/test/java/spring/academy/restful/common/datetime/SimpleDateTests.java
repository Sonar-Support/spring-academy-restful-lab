package spring.academy.restful.common.datetime;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for the "Simple Date" wrapper that tracks
 * month/date/year only, with no provision for tracking time.
 */
class SimpleDateTests {

        @Test
        void testToday() {
                SimpleDate today = SimpleDate.today();
                assertEquals(today, SimpleDate.valueOf(LocalDate.now(ZoneId.systemDefault())));
        }

        @Test
        void testValueOfLocalDate() {
                SimpleDate today = SimpleDate.today();
                LocalDate date = today.asDate();
                SimpleDate today2 = SimpleDate.valueOf(date);
                assertEquals(today, today2);
        }

        @Test
        void testValueOfTime() {
                SimpleDate today = SimpleDate.today();
                long time = today.inMilliseconds();
                SimpleDate today2 = SimpleDate.valueOf(time);
                assertEquals(today, today2);
        }
}
