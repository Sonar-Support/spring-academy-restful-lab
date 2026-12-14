package spring.academy.restful.common.datetime;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

/**
 * A simple wrapper around a local date for working with dates like 12/29/1977. Does not consider time.
 */
public class SimpleDate implements Serializable {

	private static final long serialVersionUID = 2285962420279644602L;

        private LocalDate base;

	/**
	 * Create a new simple date.
	 * @param month the month
	 * @param day the day
	 * @param year the year
	 */
	public SimpleDate(int month, int day, int year) {
                init(LocalDate.of(year, 1, 1).plusMonths(month - 1L).plusDays(day - 1L));
	}

	SimpleDate(long time) {
                init(Instant.ofEpochMilli(time).atZone(ZoneId.systemDefault()).toLocalDate());
	}

	private SimpleDate() {
                init(LocalDate.now(ZoneId.systemDefault()));
	}

        private void init(LocalDate date) {
                this.base = date;
	}

	/**
         * Returns this simple date as a <code>java.time.LocalDate</code>
         * @return this simple date as a LocalDate
	 */
        public LocalDate asDate() {
                return base;
	}

	/**
	 * Returns this date in milliseconds since 1970.
	 * @return
	 */
	public long inMilliseconds() {
                return base.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
	}

	public int compareTo(Object date) {
		SimpleDate other = (SimpleDate) date;
                return base.compareTo(other.base);
	}

	public boolean equals(Object day) {
		if (!(day instanceof SimpleDate)) {
			return false;
		}
		SimpleDate other = (SimpleDate) day;
		return (base.equals(other.base));
	}

	public int hashCode() {
		return 29 * base.hashCode();
	}

	/**
	 * Returns todays date. A convenient static factory method.
	 */
	public static SimpleDate today() {
		return new SimpleDate();
	}

	/**
         * Converts the specified date to a SimpleDate.
         * @param date the LocalDate
	 * @return the simple date
	 */
        public static SimpleDate valueOf(LocalDate date) {
                SimpleDate simpleDate = new SimpleDate();
                simpleDate.init(date);
                return simpleDate;
	}

	/**
	 * Converts the specified long time value to a SimpleDate. Will trim hour, minute, second, and millisecond fields.
	 * @param time time in millseconds since 1970
	 * @return the time as a SimpleDate
	 */
	public static SimpleDate valueOf(long time) {
		return new SimpleDate(time);
	}
	
	@Override
	public String toString() {
        return DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).format(base);
    }

}