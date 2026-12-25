package fr.ensim.interop.introrest.bot.command;

import fr.ensim.interop.introrest.joke.InvalidJokeException;
import fr.ensim.interop.introrest.joke.Joke;
import fr.ensim.interop.introrest.joke.JokeDraft;
import fr.ensim.interop.introrest.joke.JokeService;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** ajoute blague | titre | texte | note */
@Component
@Order(30)
class AddJokeCommand implements BotCommand {

	private final JokeService jokes;

	AddJokeCommand(JokeService jokes) {
		this.jokes = jokes;
	}

	@Override
	public boolean matches(ChatMessage message) {
		return message.startsWith("ajoute blague");
	}

	@Override
	public String reply(ChatMessage message) {
		String[] parts = message.text().split("\\|");
		if (parts.length != 4) {
			return "Format attendu : ajoute blague | titre | texte | note";
		}
		try {
			Joke joke = jokes.add(new JokeDraft(parts[1], parts[2], Integer.parseInt(parts[3].strip())));
			return "Blague ajoutée avec le numéro " + joke.id() + ".";
		} catch (NumberFormatException e) {
			return "Note invalide. Elle doit être un entier.";
		} catch (InvalidJokeException e) {
			return e.getMessage();
		}
	}
}
