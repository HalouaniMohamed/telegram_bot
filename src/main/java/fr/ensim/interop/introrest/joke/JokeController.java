package fr.ensim.interop.introrest.joke;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/jokes")
class JokeController {

	private final JokeService jokes;

	JokeController(JokeService jokes) {
		this.jokes = jokes;
	}

	@GetMapping
	List<Joke> list() {
		return jokes.findAll();
	}

	@GetMapping("/random")
	Joke random(@RequestParam(defaultValue = "0") int minNote, @RequestParam(defaultValue = "10") int maxNote) {
		return jokes.random(minNote, maxNote);
	}

	@GetMapping("/{id}")
	Joke get(@PathVariable int id) {
		return jokes.get(id);
	}

	@PostMapping
	ResponseEntity<Joke> add(@RequestBody JokeDraft draft) {
		Joke joke = jokes.add(draft);
		return ResponseEntity.created(URI.create("/jokes/" + joke.id())).body(joke);
	}

	@PutMapping("/{id}")
	Joke update(@PathVariable int id, @RequestBody JokeDraft draft) {
		return jokes.update(id, draft);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void delete(@PathVariable int id) {
		jokes.delete(id);
	}
}
