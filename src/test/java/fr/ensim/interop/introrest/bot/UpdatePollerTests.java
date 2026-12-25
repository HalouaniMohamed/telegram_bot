package fr.ensim.interop.introrest.bot;

import fr.ensim.interop.introrest.ExternalServiceException;
import fr.ensim.interop.introrest.telegram.TelegramClient;
import fr.ensim.interop.introrest.telegram.Update;
import org.junit.jupiter.api.Test;
import org.springframework.boot.health.contributor.Status;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

class UpdatePollerTests {

	private static final Instant START = Instant.parse("2026-01-10T08:00:00Z");

	private final TelegramClient telegram = mock(TelegramClient.class);
	private final Bot bot = mock(Bot.class);
	private final Clock clock = mock(Clock.class);

	/** The old version tried the same bad message for ever. */
	@Test
	void aMessageThatFailsDoesNotBlockTheNextOnes() {
		Update bad = new Update(5, null);
		Update good = new Update(6, null);
		when(clock.instant()).thenReturn(START);
		when(telegram.getUpdates(0)).thenReturn(List.of(bad, good));
		doThrow(new IllegalStateException("test")).when(bot).handle(bad);
		UpdatePoller poller = new UpdatePoller(telegram, bot, clock);

		poller.poll();
		poller.poll();

		verify(bot).handle(good);
		verify(telegram).getUpdates(7);
	}

	@Test
	void isUnhealthyWhenTelegramIsSilentForTooLongThenRecovers() {
		when(clock.instant()).thenReturn(START);
		UpdatePoller poller = new UpdatePoller(telegram, bot, clock);
		assertThat(poller.health().getStatus()).isEqualTo(Status.UP);

		when(telegram.getUpdates(anyLong())).thenThrow(new ExternalServiceException("Telegram", "test"));
		when(clock.instant()).thenReturn(START.plusSeconds(121));
		poller.poll();
		assertThat(poller.health().getStatus()).isEqualTo(Status.DOWN);

		reset(telegram);
		poller.poll();
		assertThat(poller.health().getStatus()).isEqualTo(Status.UP);
	}
}
