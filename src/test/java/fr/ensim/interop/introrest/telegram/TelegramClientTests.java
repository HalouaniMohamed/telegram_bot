package fr.ensim.interop.introrest.telegram;

import fr.ensim.interop.introrest.ExternalServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class TelegramClientTests {

	private static final String URL = "https://telegram.test/botMY-SECRET-TOKEN";

	private MockRestServiceServer server;
	private TelegramClient telegram;

	@BeforeEach
	void setUp() {
		RestClient.Builder builder = RestClient.builder().baseUrl(URL);
		server = MockRestServiceServer.bindTo(builder).build();
		telegram = new TelegramClient(builder.build());
	}

	@Test
	void readsUpdatesAndIgnoresUnknownFields() {
		server.expect(requestTo(URL + "/getUpdates?offset=7&timeout=25")).andRespond(withSuccess("""
				{"ok": true, "result": [
				  {"update_id": 7, "message": {"message_id": 1, "chat": {"id": 42, "type": "private"}, "text": "blague"}},
				  {"update_id": 8, "edited_message": {"message_id": 1}}
				]}""", APPLICATION_JSON));

		assertThat(telegram.getUpdates(7)).containsExactly(
				new Update(7, new Update.Message(new Update.Chat(42, "private"), "blague")),
				new Update(8, null));
	}

	@Test
	void sendsAMessage() {
		server.expect(requestTo(URL + "/sendMessage"))
				.andExpect(content().json("{\"chat_id\": 42, \"text\": \"Bonjour\"}"))
				.andRespond(withSuccess());

		telegram.sendMessage(42, "Bonjour");

		server.verify();
	}

	/** The token is in the URL, and Spring puts the URL in the message of a network error. */
	@Test
	void neverPutsTheTokenInAnError() {
		server.expect(requestTo(URL + "/getUpdates?offset=0&timeout=25")).andRespond(withException(new IOException("down")));

		Throwable error = catchThrowable(() -> telegram.getUpdates(0));

		assertThat(error).isInstanceOf(ExternalServiceException.class).hasNoCause();
		assertThat(error.getMessage()).isEqualTo("Telegram call failed: IOException");
	}
}
