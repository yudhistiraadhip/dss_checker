package id.go.bi.helper;

import com.univocity.parsers.conversions.Conversion;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;

public class CsvDateTimeConverter implements Conversion<String, LocalDateTime> {

    private static final DateTimeFormatter FORMATTER = new DateTimeFormatterBuilder()
            .appendPattern("ddMMyyyy HHmmss")
            .appendPattern("[SS][SSS][S]")
            .toFormatter();

    @Override
    public LocalDateTime execute(String input) {
        if (input == null || input.trim().isEmpty()) {
            return null;
        }
        return LocalDateTime.parse(input.trim(), FORMATTER);
    }

    @Override
    public String revert(LocalDateTime input) {
        return input != null ? input.format(FORMATTER) : null;
    }
}
