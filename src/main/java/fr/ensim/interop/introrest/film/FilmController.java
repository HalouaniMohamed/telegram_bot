package fr.ensim.interop.introrest.film;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
class FilmController {

	private final FilmService films;

	FilmController(FilmService films) {
		this.films = films;
	}

	@GetMapping("/films")
	List<Film> search(@RequestParam String title) {
		return films.searchByTitle(title);
	}
}
