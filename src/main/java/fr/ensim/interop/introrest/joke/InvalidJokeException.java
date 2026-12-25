package fr.ensim.interop.introrest.joke;

/** The message is in French because the bot shows it to the user. */
public class InvalidJokeException extends RuntimeException {

	public InvalidJokeException(String message) {
		super(message);
	}
}
