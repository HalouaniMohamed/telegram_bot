package fr.ensim.interop.introrest.bot.command;

import fr.ensim.interop.introrest.joke.JokeNotFoundException;
import fr.ensim.interop.introrest.joke.JokeService;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** supprime blague 3 */
@Component
@Order(50)
class DeleteJokeCommand implements BotCommand {

	private final JokeService jokes;

	DeleteJokeCommand(JokeService jokes) {
		this.jokes = jokes;
	}

	@Override
	public boolean matches(ChatMessage message) {
		return message.startsWith("supprime blague");
	}

	@Override
	public String reply(ChatMessage message) {
		String[] parts = message.text().split("\\s+");
		if (parts.length != 3) {
			return "Format attendu : supprime blague id";
		}
		try {
			int id = Integer.parseInt(parts[2]);
			jokes.delete(id);
			return "Blague " + id + " supprimée.";
		} catch (NumberFormatException e) {
			return "L'id doit être un entier.";
		} catch (JokeNotFoundException e) {
			return e.getMessage();
		}
	}
}
