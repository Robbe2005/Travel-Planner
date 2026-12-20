package be.uantwerpen.sd.project.view;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Presentation helpers: turning model values (cents, yyyyMMdd ints) into text and back.
 */
final class ViewFormat {

    private ViewFormat() { }

    /** 70000 -> "700.00 EUR" */
    static String price(int cents) {
        return String.format(Locale.ROOT, "%.2f EUR", cents / 100.0);
    }

    /** 70000 -> "700.00" (for input fields) */
    static String euroInput(int cents) {
        return String.format(Locale.ROOT, "%.2f", cents / 100.0);
    }

    /** 20261210 -> "2026-12-10" */
    static String date(int yyyymmdd) {
        String s = String.valueOf(yyyymmdd);
        if (s.length() != 8) {
            return s;
        }
        return s.substring(0, 4) + "-" + s.substring(4, 6) + "-" + s.substring(6);
    }

    /**
     * Parses "2026-12-10" or "20261210" to the model's int format (20261210).
     *
     * @throws DateTimeParseException if the text is not a valid date
     */
    static int parseDate(String text) {
        LocalDate date = LocalDate.parse(text.trim().replace("-", ""), DateTimeFormatter.BASIC_ISO_DATE);
        return date.getYear() * 10000 + date.getMonthValue() * 100 + date.getDayOfMonth();
    }

    /**
     * Parses an amount in euros ("12.50" or "12,5") to cents.
     *
     * @throws NumberFormatException if the text is not a valid amount
     */
    static int parseCents(String text) {
        try {
            return new BigDecimal(text.trim().replace(',', '.'))
                    .movePointRight(2)
                    .setScale(0, RoundingMode.HALF_UP)
                    .intValueExact();
        } catch (ArithmeticException e) {
            throw new NumberFormatException("Amount out of range");
        }
    }
}
