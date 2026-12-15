package id.go.bi.helper;

import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class DateTimeFormatterHelper {
	private static DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	private static DateTimeFormatter df = DateTimeFormatter.ofPattern("ddMMyyyy");
	
	public static LocalDate toLD(String rawDateTime) {
		return LocalDate.parse(rawDateTime, df);
	}
	
	public static LocalDate toLD(LocalDateTime ldt) {
		return ldt.toLocalDate();
	}
	
	public static LocalDateTime toLDT(String rawDateTime) {
		return LocalDateTime.parse(rawDateTime, dtf);
	}
	
	public static String fromLDT(LocalDateTime localDateTime) {
		return dtf.format(localDateTime);
	}
	
	public static String fromStringLDT(String stringLocalDateTime) {
		LocalDateTime localDateTime = LocalDateTime.parse(stringLocalDateTime, dtf);
		return df.format(localDateTime);
	}
}
