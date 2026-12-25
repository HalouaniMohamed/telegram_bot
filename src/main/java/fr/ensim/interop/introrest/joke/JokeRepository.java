package fr.ensim.interop.introrest.joke;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
class JokeRepository {

	private final JdbcClient jdbc;

	JokeRepository(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	List<Joke> findAll() {
		return jdbc.sql("SELECT id, titre, texte, note FROM joke ORDER BY id").query(Joke.class).list();
	}

	Optional<Joke> findById(int id) {
		return jdbc.sql("SELECT id, titre, texte, note FROM joke WHERE id = :id")
				.param("id", id)
				.query(Joke.class)
				.optional();
	}

	Optional<Joke> findRandom(int minNote, int maxNote) {
		return jdbc.sql("""
						SELECT id, titre, texte, note FROM joke
						WHERE note BETWEEN :min AND :max
						ORDER BY RAND() LIMIT 1""")
				.param("min", minNote)
				.param("max", maxNote)
				.query(Joke.class)
				.optional();
	}

	Joke insert(JokeDraft draft) {
		GeneratedKeyHolder key = new GeneratedKeyHolder();
		jdbc.sql("INSERT INTO joke (titre, texte, note) VALUES (:titre, :texte, :note)")
				.paramSource(draft)
				.update(key, "id");
		return new Joke(key.getKeyAs(Integer.class), draft.titre(), draft.texte(), draft.note());
	}

	/** Returns false when no joke has this id. */
	boolean update(int id, JokeDraft draft) {
		return jdbc.sql("UPDATE joke SET titre = :titre, texte = :texte, note = :note WHERE id = :id")
				.param("titre", draft.titre())
				.param("texte", draft.texte())
				.param("note", draft.note())
				.param("id", id)
				.update() == 1;
	}

	/** Returns false when no joke has this id. */
	boolean delete(int id) {
		return jdbc.sql("DELETE FROM joke WHERE id = :id").param("id", id).update() == 1;
	}
}
