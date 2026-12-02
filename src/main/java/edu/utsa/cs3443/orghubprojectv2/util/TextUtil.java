package edu.utsa.cs3443.orghubprojectv2.util;

/**
 * Small text helpers shared by the JavaFX screens and the data managers.
 * Keeping these rules in one place means every screen saves and validates text the same way.
 */
public final class TextUtil {

    private TextUtil() {
        // utility class: do not create instances
    }

    /**
     * Makes text safe for a comma-separated data file by replacing commas with spaces.
     * The data files use one record per line, so callers that accept multi-line input
     * should use {@link #cleanCsvLine(String)} instead.
     *
     * @param text text typed by the user (may be null)
     * @return the text with every comma replaced by a space
     */
    public static String cleanCsv(String text) {
        return text == null ? "" : text.replace(",", " ");
    }

    /**
     * Like {@link #cleanCsv(String)}, but also trims the text and collapses line breaks.
     * Used for multi-line form fields such as an event description, which must stay on
     * one line in events.csv.
     *
     * @param text text typed by the user (may be null)
     * @return one clean line with no commas
     */
    public static String cleanCsvLine(String text) {
        return text == null ? "" : text.trim().replaceAll("\\s*[\\r\\n]+\\s*", " ").replace(",", " ");
    }

    /**
     * Basic email format check: something@something.something, with no spaces or commas.
     * It is intentionally simple; the project only needs to catch obvious typos.
     *
     * @param email the email address to check
     * @return true when the text looks like an email address
     */
    public static boolean isValidEmail(String email) {
        return email != null && email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    }

    /**
     * Stricter email check for text that is written straight to a CSV file.
     * Commas are not allowed because they would split the record into extra columns.
     *
     * @param email the email address to check
     * @return true when the text looks like an email address and contains no comma
     */
    public static boolean isValidCsvEmail(String email) {
        return email != null && email.matches("[^@\\s,]+@[^@\\s,]+\\.[^@\\s,]+");
    }
}
