package fr.ensim.interop.introrest.film;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.ensim.interop.introrest.ExternalServiceException;
import fr.ensim.interop.introrest.config.OmdbProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

/** Searches films on OMDb. OMDb can only search in the titles: it has no search by genre. */
@Service
public class FilmService {

	private static final String SERVICE = "OMDb";
	private static final int MAX_FILMS = 3;

	private final RestClient http;
	private final OmdbProperties properties;

	FilmService(RestClient omdbRestClient, OmdbProperties properties) {
		this.http = omdbRestClient;
		this.properties = properties;
	}

	public List<Film> searchByTitle(String title) {
		SearchResponse response;
		try {
			response = http.get()
					.uri("?apikey={key}&type=movie&s={title}", properties.apiKey(), title)
					.retrieve()
					.body(SearchResponse.class);
		} catch (RestClientException e) {
			throw new ExternalServiceException(SERVICE, e);
		}
		// When nothing matches, OMDb answers 200 with an "Error" field and no "Search" field.
		if (response == null || response.search() == null) {
			return List.of();
		}
		return response.search().stream()
				.limit(MAX_FILMS)
				.map(result -> new Film(result.title(), result.year()))
				.toList();
	}

	private record SearchResponse(@JsonProperty("Search") List<Result> search) {
	}

	private record Result(@JsonProperty("Title") String title, @JsonProperty("Year") String year) {
	}
}
