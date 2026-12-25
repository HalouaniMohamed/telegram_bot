package fr.ensim.interop.introrest.bot.command;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(10)
class HelpCommand implements BotCommand {

	static final String HELP = """
			Voici ce que je comprends :
			• blague, bonne blague, blague nulle
			• ajoute blague | titre | texte | note
			• modifie blague | id | titre | texte | note
			• supprime blague id
			• météo Paris, météo Lyon demain
			• film, ou film suivi d'un mot du titre""";

	@Override
	public boolean matches(ChatMessage message) {
		return message.startsWith("/start") || message.startsWith("/help") || message.normalized().equals("aide");
	}

	@Override
	public String reply(ChatMessage message) {
		return HELP;
	}
}
