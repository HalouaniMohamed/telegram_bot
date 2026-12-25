package fr.ensim.interop.introrest.telegram;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * One event from Telegram. Only the fields that the bot needs; the others are ignored.
 * The message is null for events such as an edited message, and its text is null for a photo.
 */
public record Update(@JsonProperty("update_id") long id, Message message) {

	public record Message(Chat chat, String text) {
	}

	public record Chat(long id, String type) {
	}
}
