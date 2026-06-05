package platform.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public final class InputParsers {

    private InputParsers() {
    }

    public static java.sql.Date parseSqlDate(String text, String pattern) throws ParseException {
        return new java.sql.Date(parseDate(text, pattern).getTime());
    }

    public static java.sql.Time parseSqlTime(String text, String pattern) throws ParseException {
        return new java.sql.Time(parseDate(text, pattern).getTime());
    }

    public static Date parseDate(String text, String pattern) throws ParseException {
        SimpleDateFormat format = new SimpleDateFormat(pattern);
        format.setLenient(false);
        return format.parse(text);
    }
}
