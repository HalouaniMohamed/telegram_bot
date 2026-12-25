package fr.ensim.interop.introrest.bot.command;

import fr.ensim.interop.introrest.film.Film;
import fr.ensim.interop.introrest.film.FilmService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
class FilmSearchReply {

	private final FilmService films;

	FilmSearchReply(FilmService films) {
		this.films = films;
	}

	String forTitle(String title) {
		List<Film> found = films.searchByTitle(title);
		if (found.isEmpty()) {
			return "Aucun film trouvé pour « " + title + " ».";
		}
		return found.stream()
				.map(film -> "🎞 " + film.title() + " (" + film.year() + ")")
				.collect(Collectors.joining("\n", "🎬 Films pour « " + title + " » :\n", ""));
	}
}
