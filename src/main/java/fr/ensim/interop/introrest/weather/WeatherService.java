package fr.ensim.interop.introrest.weather;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import fr.ensim.interop.introrest.ExternalServiceException;
import fr.ensim.interop.introrest.config.WeatherProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Reads the weather from OpenWeather. */
@Service
public class WeatherService {

	private static final String SERVICE = "OpenWeather";
	private static final int NOON = 12;
	private static final int FORECAST_DAYS = 2;

	private final RestClient http;
	private final WeatherProperties properties;
	private final Clock clock;

	WeatherService(RestClient weatherRestClient, WeatherProperties properties, Clock clock) {
		this.http = weatherRestClient;
		this.properties = properties;
		this.clock = clock;
	}

	public Weather current(String city) {
		return weather(city, List.of());
	}

	public Weather withForecast(String city) {
		return weather(city, forecasts(city));
	}

	private Weather weather(String city, List<Weather.Forecast> forecasts) {
		CurrentResponse now = call("/weather", city, CurrentResponse.class);
		return new Weather(now.name(), describe(now.weather()), now.main().temp(), forecasts);
	}

	/** OpenWeather gives one value every 3 hours. Keep the one at noon, for the next two days. */
	private List<Weather.Forecast> forecasts(String city) {
		LocalDate today = LocalDate.now(clock);
		return call("/forecast", city, ForecastResponse.class).list().stream()
				.filter(slot -> slot.time().getHour() == NOON && slot.time().toLocalDate().isAfter(today))
				.limit(FORECAST_DAYS)
				.map(slot -> new Weather.Forecast(slot.time().toLocalDate(), describe(slot.weather()), slot.main().temp()))
				.toList();
	}

	private <T> T call(String path, String city, Class<T> type) {
		try {
			T body = http.get()
					.uri(path + "?q={city}&appid={key}&units=metric&lang=fr", city, properties.apiKey())
					.retrieve()
					.body(type);
			if (body == null) {
				throw new ExternalServiceException(SERVICE, "empty answer");
			}
			return body;
		} catch (HttpClientErrorException.NotFound e) {
			throw new CityNotFoundException(city);
		} catch (RestClientException e) {
			throw new ExternalServiceException(SERVICE, e);
		}
	}

	private static String describe(List<Condition> conditions) {
		return conditions == null || conditions.isEmpty() ? "?" : conditions.getFirst().description();
	}

	// Only the fields that the bot needs from the OpenWeather answers.

	private record CurrentResponse(String name, Measures main, List<Condition> weather) {
	}

	private record ForecastResponse(List<Slot> list) {
	}

	private record Slot(@JsonProperty("dt_txt") @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime time,
			Measures main, List<Condition> weather) {
	}

	private record Measures(double temp) {
	}

	private record Condition(String description) {
	}
}
