package gym.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Optional;

/** Parses and formats dates as dd/MM/yyyy. Parsing is STRICT, so impossible dates are rejected. */
public final class DateUtil {

    public static final String PATTERN_HINT = "dd/MM/yyyy";

    // 'uuuu' + STRICT: "45/02/2026", "30/02/2026" and "29/02/2025" all fail to parse.
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private DateUtil() {
    }

    public static Optional<LocalDate> parse(String text) {
        if (text == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDate.parse(text.trim(), FORMAT));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    public static String format(LocalDate date) {
        return date.format(FORMAT);
    }
}
