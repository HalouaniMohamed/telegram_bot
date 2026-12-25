package fr.ensim.interop.introrest.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;

/**
 * One HTTP client per external service. Each one has timeouts: without them, a service
 * that never answers would block the bot for ever.
 */
@Configuration
class HttpClientsConfig {

	private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);

	@Bean
	RestClient telegramRestClient(RestClient.Builder builder, TelegramProperties properties) {
		// Telegram keeps a getUpdates call open for up to 25 seconds, so wait longer than that.
		return build(builder, properties.apiUrl() + properties.token(), Duration.ofSeconds(35));
	}

	@Bean
	RestClient weatherRestClient(RestClient.Builder builder, WeatherProperties properties) {
		return build(builder, properties.apiUrl(), Duration.ofSeconds(10));
	}

	@Bean
	RestClient omdbRestClient(RestClient.Builder builder, OmdbProperties properties) {
		return build(builder, properties.apiUrl(), Duration.ofSeconds(10));
	}

	@Bean
	Clock clock() {
		return Clock.systemUTC();
	}

	private static RestClient build(RestClient.Builder builder, String baseUrl, Duration readTimeout) {
		HttpClient httpClient = HttpClient.newBuilder().connectTimeout(CONNECT_TIMEOUT).build();
		JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
		requestFactory.setReadTimeout(readTimeout);
		return builder.baseUrl(baseUrl).requestFactory(requestFactory).build();
	}
}
