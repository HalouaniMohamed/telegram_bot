package fr.ensim.interop.introrest.telegram;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Sends a message to a Telegram chat, for example from a script. */
@RestController
class MessageController {

	private final TelegramClient telegram;

	MessageController(TelegramClient telegram) {
		this.telegram = telegram;
	}

	@PostMapping("/messages")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void send(@RequestBody MessageRequest request) {
		telegram.sendMessage(request.chatId(), request.text());
	}

	record MessageRequest(long chatId, String text) {
	}
}
