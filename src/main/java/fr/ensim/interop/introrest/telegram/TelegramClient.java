package fr.ensim.interop.introrest.telegram;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.ensim.interop.introrest.ExternalServiceException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

/** The two calls to the Telegram Bot API that the bot needs. */
@Component
public class TelegramClient {

	private static final String SERVICE = "Telegram";
	/** Long polling: Telegram answers at the first message, or after this time if there is none. */
	private static final int LONG_POLLING_SECONDS = 25;

	private final RestClient http;

	TelegramClient(RestClient telegramRestClient) {
		this.http = telegramRestClient;
	}

	/** Asking for an offset also tells Telegram that all the updates before it are done. */
	public List<Update> getUpdates(long offset) {
		try {
			UpdatesResponse response = http.get()
					.uri("/getUpdates?offset={offset}&timeout={timeout}", offset, LONG_POLLING_SECONDS)
					.retrieve()
					.body(UpdatesResponse.class);
			return response == null || response.result() == null ? List.of() : response.result();
		} catch (RestClientException e) {
			throw new ExternalServiceException(SERVICE, e);
		}
	}

	public void sendMessage(long chatId, String text) {
		try {
			http.post()
					.uri("/sendMessage")
					.contentType(MediaType.APPLICATION_JSON)
					.body(new SendMessageRequest(chatId, text))
					.retrieve()
					.toBodilessEntity();
		} catch (RestClientException e) {
			throw new ExternalServiceException(SERVICE, e);
		}
	}

	private record UpdatesResponse(List<Update> result) {
	}

	private record SendMessageRequest(@JsonProperty("chat_id") long chatId, String text) {
	}
}
