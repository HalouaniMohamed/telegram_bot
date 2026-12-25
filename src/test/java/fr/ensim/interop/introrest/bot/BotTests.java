package fr.ensim.interop.introrest.bot;

import fr.ensim.interop.introrest.ExternalServiceException;
import fr.ensim.interop.introrest.film.Film;
import fr.ensim.interop.introrest.film.FilmService;
import fr.ensim.interop.introrest.telegram.TelegramClient;
import fr.ensim.interop.introrest.telegram.Update;
import fr.ensim.interop.introrest.weather.Weather;
import fr.ensim.interop.introrest.weather.WeatherService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/** Whole conversations: the real commands and the real database, but no real network. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BotTests {

	private static final long CHAT = 42;

	@Autowired
	private Bot bot;
	@MockitoBean
	private TelegramClient telegram;
	@MockitoBean
	private WeatherService weather;
	@MockitoBean
	private FilmService films;

	@Test
	void choosesAJokeByItsRating() {
		assertThat(ask("Raconte une bonne blague")).contains("programmeurs", "8/10");
		assertThat(ask("blague nulle")).contains("3/10");
	}

	@Test
	void addsChangesAndDeletesAJoke() {
		String added = ask("Ajoute blague | Chat | Miaou | 10");
		assertThat(added).startsWith("Blague ajoutée avec le numéro ");
		String id = added.replaceAll("\\D", "");

		assertThat(ask("modifie blague | " + id + " | Chat | Ouaf | 0")).isEqualTo("Blague " + id + " modifiée.");
		assertThat(ask("supprime blague " + id)).isEqualTo("Blague " + id + " supprimée.");
		assertThat(ask("supprime blague " + id)).isEqualTo("Aucune blague n'a le numéro " + id + ".");
	}

	@Test
	void explainsABadJokeMessage() {
		assertThat(ask("ajoute blague Miaou")).startsWith("Format attendu");
		assertThat(ask("ajoute blague | Chat | Miaou | dix")).startsWith("Note invalide");
		assertThat(ask("ajoute blague | Chat | Miaou | 11")).isEqualTo("La note doit être entre 0 et 10.");
	}

	@Test
	void givesTheWeatherWithAForecastOnlyOnRequest() {
		when(weather.current("Paris")).thenReturn(new Weather("Paris", "nuageux", 11.6, List.of()));
		when(weather.withForecast("Lyon")).thenReturn(new Weather("Lyon", "pluie", 9,
				List.of(new Weather.Forecast(LocalDate.of(2026, 1, 12), "neige", -1.2))));

		assertThat(ask("Météo Paris")).isEqualTo("🌤 Météo à Paris : nuageux, 12 °C");
		assertThat(ask("meteo Lyon demain")).endsWith("🗓 lundi 12 janvier : neige, -1 °C");
	}

	@Test
	void remembersThatItAskedForAFilm() {
		when(films.searchByTitle("Matrix")).thenReturn(List.of(new Film("The Matrix", "1999")));

		assertThat(ask("je veux un film")).startsWith("Quel mot");
		assertThat(ask("Matrix")).contains("The Matrix (1999)");
		assertThat(ask("Matrix")).startsWith("Je n'ai pas compris");
		assertThat(ask("Film Matrix")).contains("The Matrix (1999)");
	}

	@Test
	void doesNotStayBlockedWhenTheFilmServiceIsDown() {
		when(films.searchByTitle(any())).thenThrow(new ExternalServiceException("OMDb", "test"));

		ask("film");
		assertThat(ask("Matrix")).startsWith("Le service ne répond pas");
		assertThat(ask("aide")).startsWith("Voici ce que je comprends");
	}

	@Test
	void staysSilentInAGroupAndForAMessageWithoutText() {
		bot.handle(new Update(1, new Update.Message(new Update.Chat(CHAT, "group"), "bonjour")));
		bot.handle(new Update(2, new Update.Message(new Update.Chat(CHAT, "private"), null)));
		bot.handle(new Update(3, null));

		verify(telegram, never()).sendMessage(anyLong(), any());
	}

	private String ask(String text) {
		clearInvocations(telegram);
		bot.handle(new Update(1, new Update.Message(new Update.Chat(CHAT, "private"), text)));
		ArgumentCaptor<String> reply = ArgumentCaptor.forClass(String.class);
		verify(telegram).sendMessage(eq(CHAT), reply.capture());
		return reply.getValue();
	}
}
