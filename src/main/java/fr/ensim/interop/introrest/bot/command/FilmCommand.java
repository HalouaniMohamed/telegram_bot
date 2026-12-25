package fr.ensim.interop.introrest.bot.command;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** "film matrix" searches at once. "film" alone asks for a title: see FilmAnswerCommand. */
@Component
@Order(80)
class FilmCommand implements BotCommand {

	private static final String KEYWORD = "film ";

	private final FilmConversations conversations;
	private final FilmSearchReply search;

	FilmCommand(FilmConversations conversations, FilmSearchReply search) {
		this.conversations = conversations;
		this.search = search;
	}

	@Override
	public boolean matches(ChatMessage message) {
		return message.contains("film") || message.contains("movie");
	}

	@Override
	public String reply(ChatMessage message) {
		if (message.startsWith(KEYWORD)) {
			return search.forTitle(message.text().substring(KEYWORD.length()).strip());
		}
		conversations.start(message.chatId());
		return "Quel mot chercher dans le titre ? (en anglais de préférence, ex : matrix, love, war)";
	}
}
