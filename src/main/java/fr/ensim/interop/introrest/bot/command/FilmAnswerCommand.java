package fr.ensim.interop.introrest.bot.command;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** The second message of the film conversation: whatever the user writes is the search. */
@Component
@Order(20)
class FilmAnswerCommand implements BotCommand {

	private final FilmConversations conversations;
	private final FilmSearchReply search;

	FilmAnswerCommand(FilmConversations conversations, FilmSearchReply search) {
		this.conversations = conversations;
		this.search = search;
	}

	@Override
	public boolean matches(ChatMessage message) {
		return conversations.isWaiting(message.chatId());
	}

	@Override
	public String reply(ChatMessage message) {
		// End the conversation first. If the search fails, the user is not stuck in it.
		conversations.end(message.chatId());
		return search.forTitle(message.text());
	}
}
