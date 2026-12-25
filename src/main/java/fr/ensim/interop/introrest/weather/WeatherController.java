package fr.ensim.interop.introrest.weather;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class WeatherController {

	private final WeatherService weather;

	WeatherController(WeatherService weather) {
		this.weather = weather;
	}

	@GetMapping("/weather")
	Weather get(@RequestParam String city, @RequestParam(defaultValue = "false") boolean forecast) {
		return forecast ? weather.withForecast(city) : weather.current(city);
	}
}
