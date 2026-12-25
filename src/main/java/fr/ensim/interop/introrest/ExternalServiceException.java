package fr.ensim.interop.introrest;

import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/** Telegram, OpenWeather or OMDb did not answer correctly. */
public class ExternalServiceException extends RuntimeException {

	/**
	 * The original exception is not kept as the cause: its message can contain the URL,
	 * and the Telegram URL contains the bot token. It would end up in the logs.
	 */
	public ExternalServiceException(String service, RestClientException error) {
		super(service + " call failed: " + reason(error));
	}

	public ExternalServiceException(String service, String reason) {
		super(service + " call failed: " + reason);
	}

	private static String reason(RestClientException error) {
		if (error instanceof RestClientResponseException response) {
			return "HTTP " + response.getStatusCode().value();
		}
		Throwable cause = error.getCause();
		return (cause != null ? cause : error).getClass().getSimpleName();
	}
}
