package fr.ensim.interop.introrest.bot.command;

import fr.ensim.interop.introrest.weather.CityNotFoundException;
import fr.ensim.interop.introrest.weather.Weather;
import fr.ensim.interop.introrest.weather.WeatherService;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** météo Paris, or météo Lyon demain for a forecast. */
@Component
@Order(70)
class WeatherCommand implements BotCommand {

	private static final int IGNORE_CASE = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
	/** The city is what comes after "météo", without a small word such as "à" in front of it. */
	private static final Pattern CITY = Pattern.compile("m[ée]t[ée]o\\s+(?:(?:à|a|de|sur|pour)\\s+)?(.+)", IGNORE_CASE);
	private static final Pattern FORECAST_WORDS = Pattern.compile(
			"\\s*(?:pour\\s+|de\\s+)?(?:demain|(?:la\\s+|cette\\s+)?semaine|pr[ée]visions?)\\s*", IGNORE_CASE);
	private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.FRENCH);

	private final WeatherService weather;

	WeatherCommand(WeatherService weather) {
		this.weather = weather;
	}

	@Override
	public boolean matches(ChatMessage message) {
		return message.contains("meteo");
	}

	@Override
	public String reply(ChatMessage message) {
		String city = findCity(message.text());
		if (city.isEmpty()) {
			return "Pour quelle ville ? Écris par exemple : météo Paris, ou météo Lyon demain.";
		}
		boolean forecast = FORECAST_WORDS.matcher(message.text()).find();
		try {
			return format(forecast ? weather.withForecast(city) : weather.current(city));
		} catch (CityNotFoundException e) {
			return e.getMessage();
		}
	}

	static String findCity(String text) {
		String withoutForecast = FORECAST_WORDS.matcher(text).replaceAll(" ");
		Matcher matcher = CITY.matcher(withoutForecast.strip());
		return matcher.find() ? matcher.group(1).replaceAll("[?!.]+$", "").strip() : "";
	}

	private static String format(Weather weather) {
		StringBuilder reply = new StringBuilder("🌤 Météo à %s : %s, %s".formatted(
				weather.city(), weather.description(), degrees(weather.temperature())));
		for (Weather.Forecast day : weather.forecasts()) {
			reply.append("\n🗓 %s : %s, %s".formatted(
					DAY.format(day.date()), day.description(), degrees(day.temperature())));
		}
		return reply.toString();
	}

	private static String degrees(double temperature) {
		return Math.round(temperature) + " °C";
	}
}
