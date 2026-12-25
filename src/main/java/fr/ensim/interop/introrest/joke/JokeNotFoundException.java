package fr.ensim.interop.introrest.joke;

public class JokeNotFoundException extends RuntimeException {

	public JokeNotFoundException(String message) {
		super(message);
	}
}
