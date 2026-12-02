package edu.utsa.cs3443.orghubprojectv2.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Date and time parsing/formatting shared by the model and the screens.
 *
 * <p>Dates are stored as YYYY-MM-DD and times as "6:00 PM" in the CSV files.
 * When old or hand-edited data cannot be parsed, the helpers return {@code null}
 * so each caller can choose a friendly fallback instead of crashing.</p>
 */
public final class DateUtil {

    /** The one time format used in events.csv and in the event form. */
    public static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.US);

    private DateUtil() {
        // utility class: do not create instances
    }

    /**
     * Parses a stored date.
     *
     * @param text a date in YYYY-MM-DD format
     * @return the date, or null when the text is not a valid date
     */
    public static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException | NullPointerException e) {
            return null;
        }
    }

    /**
     * Parses a stored time such as "6:00 PM".
     *
     * @param text the time text
     * @return the time, or null when the text is not a valid time
     */
    public static LocalTime parseTime(String text) {
        try {
            return LocalTime.parse(text.trim().toUpperCase(Locale.US), TIME_FORMAT);
        } catch (DateTimeParseException | NullPointerException e) {
            return null;
        }
    }

    /**
     * Formats a stored date with the given pattern.
     *
     * @param isoDate  a date in YYYY-MM-DD format
     * @param pattern  a {@link DateTimeFormatter} pattern such as "EEEE, MMMM d"
     * @param fallback text to return when the date cannot be parsed
     * @return the formatted date, or the fallback
     */
    public static String formatDate(String isoDate, String pattern, String fallback) {
        LocalDate date = parseDate(isoDate);
        return date == null
                ? fallback
                : date.format(DateTimeFormatter.ofPattern(pattern, Locale.US));
    }

    /**
     * Formats a time in the same style the data files use, e.g. "6:00 PM".
     *
     * @param time the time to format
     * @return the formatted time
     */
    public static String formatTime(LocalTime time) {
        return time.format(TIME_FORMAT);
    }

    /**
     * Builds the half-hour choices used by the event form's time dropdown.
     *
     * @param start first time in the list
     * @param end   last time in the list (inclusive)
     * @return every half hour from start through end, formatted for display
     */
    public static List<String> halfHourlyTimes(LocalTime start, LocalTime end) {
        List<String> times = new ArrayList<>();
        for (LocalTime time = start; !time.isAfter(end); time = time.plusMinutes(30)) {
            times.add(formatTime(time));
        }
        return times;
    }
}
