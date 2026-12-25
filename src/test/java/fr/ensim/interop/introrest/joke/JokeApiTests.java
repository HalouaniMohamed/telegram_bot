package fr.ensim.interop.introrest.joke;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** The REST API with the real database. Each test is rolled back, so the order does not matter. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class JokeApiTests {

	@Autowired
	private MockMvc mvc;

	@Test
	void refusesACallWithoutTheRightToken() throws Exception {
		mvc.perform(get("/jokes")).andExpect(status().isUnauthorized());
		mvc.perform(delete("/jokes/1").header("Authorization", "Bearer wrong")).andExpect(status().isUnauthorized());
		mvc.perform(post("/messages").contentType(APPLICATION_JSON).content("{}")).andExpect(status().isUnauthorized());
		mvc.perform(get("/unknown-path")).andExpect(status().isUnauthorized());
	}

	@Test
	void healthIsOpen() throws Exception {
		mvc.perform(get("/actuator/health")).andExpect(status().isOk());
	}

	@Test
	void startsWithTheFirstJokes() throws Exception {
		mvc.perform(authorized(get("/jokes"))).andExpect(jsonPath("$.length()").value(5));
	}

	@Test
	void filtersRandomJokesByRating() throws Exception {
		mvc.perform(authorized(get("/jokes/random").param("minNote", "8")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.note").value(greaterThanOrEqualTo(8)));
		mvc.perform(authorized(get("/jokes/random").param("minNote", "10"))).andExpect(status().isNotFound());
	}

	@Test
	void addsThenReadsAJoke() throws Exception {
		String location = mvc.perform(authorized(post("/jokes")).contentType(APPLICATION_JSON)
						.content("{\"titre\":\"Nouveau\",\"texte\":\"Un test\",\"note\":5}"))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getHeader("Location");
		mvc.perform(authorized(get(location))).andExpect(jsonPath("$.texte").value("Un test"));
	}

	@Test
	void changesAJoke() throws Exception {
		mvc.perform(authorized(put("/jokes/1")).contentType(APPLICATION_JSON)
						.content("{\"titre\":\"Dev\",\"texte\":\"Autre texte\",\"note\":2}"))
				.andExpect(status().isOk());
		mvc.perform(authorized(get("/jokes/1")))
				.andExpect(jsonPath("$.texte").value("Autre texte"))
				.andExpect(jsonPath("$.note").value(2));
	}

	@Test
	void deletesAJokeOnlyOnce() throws Exception {
		mvc.perform(authorized(delete("/jokes/1"))).andExpect(status().isNoContent());
		mvc.perform(authorized(delete("/jokes/1"))).andExpect(status().isNotFound());
	}

	@Test
	void explainsWhyAJokeIsInvalid() throws Exception {
		mvc.perform(authorized(post("/jokes")).contentType(APPLICATION_JSON)
						.content("{\"titre\":\"Nouveau\",\"texte\":\"Un test\",\"note\":11}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("La note doit être entre 0 et 10."));
	}

	private static MockHttpServletRequestBuilder authorized(MockHttpServletRequestBuilder request) {
		return request.header("Authorization", "Bearer secret");
	}
}
