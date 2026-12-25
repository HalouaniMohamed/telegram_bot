package fr.ensim.interop.introrest.joke;

import org.springframework.stereotype.Service;

import java.util.List;

/** The joke rules. The REST API and the bot commands both use this class. */
@Service
public class JokeService {

	private final JokeRepository repository;

	JokeService(JokeRepository repository) {
		this.repository = repository;
	}

	public List<Joke> findAll() {
		return repository.findAll();
	}

	public Joke get(int id) {
		return repository.findById(id).orElseThrow(() -> unknownId(id));
	}

	public Joke random(int minNote, int maxNote) {
		return repository.findRandom(minNote, maxNote)
				.orElseThrow(() -> new JokeNotFoundException("Aucune blague ne correspond."));
	}

	public Joke add(JokeDraft draft) {
		return repository.insert(draft);
	}

	public Joke update(int id, JokeDraft draft) {
		if (!repository.update(id, draft)) {
			throw unknownId(id);
		}
		return new Joke(id, draft.titre(), draft.texte(), draft.note());
	}

	public void delete(int id) {
		if (!repository.delete(id)) {
			throw unknownId(id);
		}
	}

	private static JokeNotFoundException unknownId(int id) {
		return new JokeNotFoundException("Aucune blague n'a le numéro " + id + ".");
	}
}
