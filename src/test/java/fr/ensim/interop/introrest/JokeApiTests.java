package fr.ensim.interop.introrest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
		"telegram.polling.enabled=false",
		"telegram.token=test",
		"open.weather.api.token=test",
		"omdb.api.key=test",
		"api.token=secret"
})
@AutoConfigureMockMvc
class JokeApiTests {

	private static final String AUTH = "Bearer secret";

	@Autowired
	private MockMvc mvc;

	@Test
	void refusesACallWithoutTheToken() throws Exception {
		mvc.perform(get("/joke")).andExpect(status().isUnauthorized());
		mvc.perform(delete("/joke/1").header("Authorization", "Bearer wrong")).andExpect(status().isUnauthorized());
		mvc.perform(post("/message").contentType(APPLICATION_JSON).content("{}")).andExpect(status().isUnauthorized());
	}

	@Test
	void filtersJokesByRating() throws Exception {
		mvc.perform(get("/joke").param("rate", ">7").header("Authorization", AUTH))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.note", greaterThan(7)));
	}

	@Test
	void addsAJoke() throws Exception {
		mvc.perform(post("/joke").header("Authorization", AUTH).contentType(APPLICATION_JSON)
						.content("{\"titre\":\"Nouveau\",\"texte\":\"Un test\",\"note\":5}"))
				.andExpect(status().isOk());
		mvc.perform(get("/joke").param("titre", "Nouveau").header("Authorization", AUTH))
				.andExpect(jsonPath("$.texte").value("Un test"));
	}
}
