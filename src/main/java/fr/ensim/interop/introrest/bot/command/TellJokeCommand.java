package fr.ensim.interop.introrest.bot.command;

import fr.ensim.interop.introrest.joke.Joke;
import fr.ensim.interop.introrest.joke.JokeNotFoundException;
import fr.ensim.interop.introrest.joke.JokeService;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Any sentence with "blague". "bonne" or "top" asks for a good one, "nulle" for a bad one. */
@Component
@Order(60)
class TellJokeCommand implements BotCommand {

	private static final int GOOD_FROM = 8;
	private static final int BAD_UP_TO = 3;

	private final JokeService jokes;

	TellJokeCommand(JokeService jokes) {
		this.jokes = jokes;
	}

	@Override
	public boolean matches(ChatMessage message) {
		return message.contains("blague");
	}

	@Override
	public String reply(ChatMessage message) {
		try {
			Joke joke = choose(message);
			return "🤣 " + joke.texte() + " (n° " + joke.id() + ", note : " + joke.note() + "/10)";
		} catch (JokeNotFoundException e) {
			return e.getMessage();
		}
	}

	private Joke choose(ChatMessage message) {
		if (message.contains("nulle")) {
			return jokes.random(0, BAD_UP_TO);
		}
		if (message.contains("bonne") || message.contains("top")) {
			return jokes.random(GOOD_FROM, 10);
		}
		return jokes.random(0, 10);
	}
}
