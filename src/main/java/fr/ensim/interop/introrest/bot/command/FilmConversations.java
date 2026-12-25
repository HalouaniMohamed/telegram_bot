package fr.ensim.interop.introrest.bot.command;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Remembers the chats where the bot asked for a film title and waits for the answer. */
@Component
class FilmConversations {

	private final Set<Long> waitingChats = ConcurrentHashMap.newKeySet();

	void start(long chatId) {
		waitingChats.add(chatId);
	}

	boolean isWaiting(long chatId) {
		return waitingChats.contains(chatId);
	}

	void end(long chatId) {
		waitingChats.remove(chatId);
	}
}
