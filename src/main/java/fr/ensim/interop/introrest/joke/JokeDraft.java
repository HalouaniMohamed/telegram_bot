package fr.ensim.interop.introrest.joke;

/**
 * A joke that has no id yet. The rules are in the constructor, so an invalid joke cannot
 * exist, whether it comes from the REST API or from a Telegram message.
 */
public record JokeDraft(String titre, String texte, int note) {

	static final int MAX_TITRE = 100;
	static final int MAX_TEXTE = 1000;

	public JokeDraft {
		titre = clean(titre, "titre", MAX_TITRE);
		texte = clean(texte, "texte", MAX_TEXTE);
		if (note < 0 || note > 10) {
			throw new InvalidJokeException("La note doit être entre 0 et 10.");
		}
	}

	private static String clean(String value, String field, int max) {
		if (value == null || value.isBlank()) {
			throw new InvalidJokeException("Le " + field + " est vide.");
		}
		String trimmed = value.strip();
		if (trimmed.length() > max) {
			throw new InvalidJokeException("Le " + field + " dépasse " + max + " caractères.");
		}
		return trimmed;
	}
}
