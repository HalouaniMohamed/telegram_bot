package fr.ensim.interop.introrest.film;

import fr.ensim.interop.introrest.config.OmdbProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class FilmServiceTests {

	private static final String URL = "https://omdb.test/";

	private MockRestServiceServer server;
	private FilmService films;

	@BeforeEach
	void setUp() {
		RestClient.Builder builder = RestClient.builder().baseUrl(URL);
		server = MockRestServiceServer.bindTo(builder).build();
		films = new FilmService(builder.build(), new OmdbProperties("key", URL));
	}

	@Test
	void returnsAtMostThreeFilms() {
		// The space and the "&" must be escaped: a title cannot add a parameter to the URL.
		server.expect(requestTo(URL + "?apikey=key&type=movie&s=fast%20%26%20furious")).andRespond(withSuccess("""
				{"Search": [
				  {"Title": "One", "Year": "2001", "Poster": "N/A"},
				  {"Title": "Two", "Year": "2002"},
				  {"Title": "Three", "Year": "2003"},
				  {"Title": "Four", "Year": "2004"}
				], "Response": "True"}""", APPLICATION_JSON));

		assertThat(films.searchByTitle("fast & furious"))
				.containsExactly(new Film("One", "2001"), new Film("Two", "2002"), new Film("Three", "2003"));
	}

	@Test
	void returnsNothingWhenOmdbFindsNothing() {
		server.expect(requestTo(URL + "?apikey=key&type=movie&s=zzz"))
				.andRespond(withSuccess("{\"Response\": \"False\", \"Error\": \"Movie not found!\"}", APPLICATION_JSON));

		assertThat(films.searchByTitle("zzz")).isEmpty();
	}
}
