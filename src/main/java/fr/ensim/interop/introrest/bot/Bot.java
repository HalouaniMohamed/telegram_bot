package fr.ensim.interop.introrest.bot;

import fr.ensim.interop.introrest.ExternalServiceException;
import fr.ensim.interop.introrest.bot.command.BotCommand;
import fr.ensim.interop.introrest.bot.command.ChatMessage;
import fr.ensim.interop.introrest.telegram.TelegramClient;
import fr.ensim.interop.introrest.telegram.Update;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/** Finds the command for a message, runs it, and sends the reply. */
@Component
class Bot {

	private static final Logger log = LoggerFactory.getLogger(Bot.class);

	private final List<BotCommand> commands;
	private final TelegramClient telegram;

	/** Spring gives all the BotCommand beans, sorted by their @Order annotation. */
	Bot(List<BotCommand> commands, TelegramClient telegram) {
		this.commands = commands;
		this.telegram = telegram;
	}

	void handle(Update update) {
		if (update.message() == null || update.message().text() == null) {
			return;
		}
		ChatMessage message = ChatMessage.from(update.message());
		for (BotCommand command : commands) {
			if (command.matches(message)) {
				telegram.sendMessage(message.chatId(), reply(command, message));
				return;
			}
		}
	}

	private static String reply(BotCommand command, ChatMessage message) {
		try {
			return command.reply(message);
		} catch (ExternalServiceException e) {
			log.warn("{}: {}", command.getClass().getSimpleName(), e.getMessage());
			return "Le service ne répond pas. Réessaie dans quelques minutes.";
		}
	}
}
