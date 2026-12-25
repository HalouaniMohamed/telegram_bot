package fr.ensim.interop.introrest.weather;

import fr.ensim.interop.introrest.ExternalServiceException;
import fr.ensim.interop.introrest.config.WeatherProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class WeatherServiceTests {

	private static final String URL = "https://weather.test";
	private static final String QUERY = "?q=Lyon&appid=key&units=metric&lang=fr";
	private static final String CURRENT = """
			{"name": "Lyon", "main": {"temp": 21.4, "humidity": 50}, "weather": [{"description": "ciel dégagé"}]}""";

	private MockRestServiceServer server;
	private WeatherService weather;

	@BeforeEach
	void setUp() {
		RestClient.Builder builder = RestClient.builder().baseUrl(URL);
		server = MockRestServiceServer.bindTo(builder).build();
		Clock clock = Clock.fixed(Instant.parse("2026-01-10T08:00:00Z"), ZoneOffset.UTC);
		weather = new WeatherService(builder.build(), new WeatherProperties("key", URL), clock);
	}

	@Test
	void readsTheCurrentWeather() {
		server.expect(requestTo(URL + "/weather" + QUERY)).andRespond(withSuccess(CURRENT, APPLICATION_JSON));

		Weather lyon = weather.current("Lyon");

		assertThat(lyon.city()).isEqualTo("Lyon");
		assertThat(lyon.description()).isEqualTo("ciel dégagé");
		assertThat(lyon.temperature()).isEqualTo(21.4);
	}

	@Test
	void keepsTheNextTwoDaysAtNoonAndNotToday() {
		server.expect(requestTo(URL + "/forecast" + QUERY)).andRespond(withSuccess("""
				{"list": [
				  {"dt_txt": "2026-01-10 12:00:00", "main": {"temp": 1}, "weather": [{"description": "today"}]},
				  {"dt_txt": "2026-01-11 09:00:00", "main": {"temp": 2}, "weather": [{"description": "morning"}]},
				  {"dt_txt": "2026-01-11 12:00:00", "main": {"temp": 3}, "weather": [{"description": "pluie"}]},
				  {"dt_txt": "2026-01-12 12:00:00", "main": {"temp": 4}, "weather": [{"description": "neige"}]},
				  {"dt_txt": "2026-01-13 12:00:00", "main": {"temp": 5}, "weather": [{"description": "too far"}]}
				]}""", APPLICATION_JSON));
		server.expect(requestTo(URL + "/weather" + QUERY)).andRespond(withSuccess(CURRENT, APPLICATION_JSON));

		assertThat(weather.withForecast("Lyon").forecasts()).containsExactly(
				new Weather.Forecast(LocalDate.of(2026, 1, 11), "pluie", 3),
				new Weather.Forecast(LocalDate.of(2026, 1, 12), "neige", 4));
	}

	@Test
	void saysThatTheCityIsUnknown() {
		server.expect(requestTo(URL + "/weather" + QUERY)).andRespond(withStatus(HttpStatus.NOT_FOUND));

		assertThatThrownBy(() -> weather.current("Lyon")).isInstanceOf(CityNotFoundException.class);
	}

	@Test
	void reportsAnotherErrorWithoutTheKey() {
		server.expect(requestTo(URL + "/weather" + QUERY)).andRespond(withUnauthorizedRequest());

		assertThatThrownBy(() -> weather.current("Lyon"))
				.isInstanceOf(ExternalServiceException.class)
				.hasMessage("OpenWeather call failed: HTTP 401");
	}
}
