package fr.ensim.interop.introrest.bot.command;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class WeatherCommandTests {

	@ParameterizedTest
	@CsvSource({
			"meteo Paris, Paris",
			"Météo à Lyon ?, Lyon",
			"quelle est la météo a Le Mans, Le Mans",
			"météo Lyon demain, Lyon",
			"météo demain à Lyon, Lyon",
			"météo de la semaine à Nantes, Nantes",
			"prévisions météo pour La Rochelle, La Rochelle",
			"MÉTÉO Saint-Étienne cette semaine, Saint-Étienne",
			"météo, ''",
			"météo demain, ''"
	})
	void findsTheCity(String text, String city) {
		assertThat(WeatherCommand.findCity(text)).isEqualTo(city);
	}
}
