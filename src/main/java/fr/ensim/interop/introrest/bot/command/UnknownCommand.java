package fr.ensim.interop.introrest.bot.command;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** The last command: it answers when no other one does. In a group, the bot stays silent. */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
class UnknownCommand implements BotCommand {

	@Override
	public boolean matches(ChatMessage message) {
		return message.privateChat();
	}

	@Override
	public String reply(ChatMessage message) {
		return "Je n'ai pas compris.\n\n" + HelpCommand.HELP;
	}
}
