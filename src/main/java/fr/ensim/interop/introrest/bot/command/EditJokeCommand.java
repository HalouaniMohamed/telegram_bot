package fr.ensim.interop.introrest.bot.command;

import fr.ensim.interop.introrest.joke.InvalidJokeException;
import fr.ensim.interop.introrest.joke.JokeDraft;
import fr.ensim.interop.introrest.joke.JokeNotFoundException;
import fr.ensim.interop.introrest.joke.JokeService;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** modifie blague | id | titre | texte | note */
@Component
@Order(40)
class EditJokeCommand implements BotCommand {

	private final JokeService jokes;

	EditJokeCommand(JokeService jokes) {
		this.jokes = jokes;
	}

	@Override
	public boolean matches(ChatMessage message) {
		return message.startsWith("modifie blague");
	}

	@Override
	public String reply(ChatMessage message) {
		String[] parts = message.text().split("\\|");
		if (parts.length != 5) {
			return "Format attendu : modifie blague | id | titre | texte | note";
		}
		try {
			int id = Integer.parseInt(parts[1].strip());
			jokes.update(id, new JokeDraft(parts[2], parts[3], Integer.parseInt(parts[4].strip())));
			return "Blague " + id + " modifiée.";
		} catch (NumberFormatException e) {
			return "L'id et la note doivent être des entiers.";
		} catch (InvalidJokeException | JokeNotFoundException e) {
			return e.getMessage();
		}
	}
}
