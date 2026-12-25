package fr.ensim.interop.introrest.bot.command;

import fr.ensim.interop.introrest.telegram.Update;

import java.text.Normalizer;
import java.util.Locale;

/**
 * A text message from a user.
 *
 * @param text       what the user wrote
 * @param normalized the same text in lower case and without accents, to look for keywords
 */
public record ChatMessage(long chatId, boolean privateChat, String text, String normalized) {

	public static ChatMessage from(Update.Message message) {
		// NFC: "é" is always one character, whatever the phone of the user sends.
		String text = Normalizer.normalize(message.text().strip(), Normalizer.Form.NFC);
		return new ChatMessage(message.chat().id(), "private".equals(message.chat().type()), text, normalize(text));
	}

	boolean startsWith(String keyword) {
		return normalized.startsWith(keyword);
	}

	boolean contains(String keyword) {
		return normalized.contains(keyword);
	}

	/** "Météo" becomes "meteo": split each letter from its accent, then remove the accents. */
	private static String normalize(String text) {
		return Normalizer.normalize(text, Normalizer.Form.NFD)
				.replaceAll("\\p{M}", "")
				.toLowerCase(Locale.ROOT);
	}
}
