package fr.ensim.interop.introrest.bot;

import fr.ensim.interop.introrest.ExternalServiceException;
import fr.ensim.interop.introrest.telegram.TelegramClient;
import fr.ensim.interop.introrest.telegram.Update;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Asks Telegram for the new messages, again and again, and gives them to the bot.
 * It is also a health indicator: a bot that no longer hears Telegram is not healthy,
 * even if its process still runs.
 */
@Component("telegramPolling")
@ConditionalOnProperty("telegram.polling.enabled")
class UpdatePoller implements HealthIndicator {

	private static final Logger log = LoggerFactory.getLogger(UpdatePoller.class);
	private static final Duration MAX_SILENCE = Duration.ofMinutes(2);

	private final TelegramClient telegram;
	private final Bot bot;
	private final Clock clock;

	private long nextOffset = 0;
	private boolean failing = false;
	// The health check reads this field from another thread, so it must be volatile.
	private volatile Instant lastSuccess;

	UpdatePoller(TelegramClient telegram, Bot bot, Clock clock) {
		this.telegram = telegram;
		this.bot = bot;
		this.clock = clock;
		this.lastSuccess = clock.instant();
	}

	/** The delay starts when the previous poll ends, so two polls never run at the same time. */
	@Scheduled(fixedDelayString = "${telegram.polling.delay}")
	void poll() {
		List<Update> updates;
		try {
			updates = telegram.getUpdates(nextOffset);
		} catch (ExternalServiceException e) {
			if (!failing) {
				log.warn("Polling stopped working, trying again until it works: {}", e.getMessage());
				failing = true;
			}
			return;
		}
		if (failing) {
			log.info("Polling works again");
			failing = false;
		}
		lastSuccess = clock.instant();

		for (Update update : updates) {
			handle(update);
			// Move on even after an error. If not, one bad message would come back for ever
			// and block all the messages behind it.
			nextOffset = update.id() + 1;
		}
	}

	private void handle(Update update) {
		try {
			bot.handle(update);
		} catch (ExternalServiceException e) {
			log.warn("Update {} got no reply: {}", update.id(), e.getMessage());
		} catch (RuntimeException e) {
			log.error("Update {} was skipped", update.id(), e);
		}
	}

	@Override
	public Health health() {
		boolean recent = lastSuccess.isAfter(clock.instant().minus(MAX_SILENCE));
		return (recent ? Health.up() : Health.down()).withDetail("lastSuccess", lastSuccess).build();
	}
}
