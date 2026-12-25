package fr.ensim.interop.introrest.weather;

import java.time.LocalDate;
import java.util.List;

public record Weather(String city, String description, double temperature, List<Forecast> forecasts) {

	public record Forecast(LocalDate date, String description, double temperature) {
	}
}
