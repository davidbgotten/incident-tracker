package io.github.davidbgotten.incidenttracker.incident;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.davidbgotten.incidenttracker.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class IncidentControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void createsIncident() throws Exception {
		String body = """
				{
				  "title": "Phishing email",
				  "description": "Employee clicked a link",
				  "type": "PHISHING",
				  "severity": "HIGH"
				}
				""";

		mockMvc.perform(post("/api/incidents")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").exists())
				.andExpect(jsonPath("$.status").value("NEW"));
	}

	@Test
	void returnsNotFoundForUnknownIncident() throws Exception {
		mockMvc.perform(get("/api/incidents/999999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Incident 999999 was not found"));
	}

	@Test
	void rejectsIncidentWithoutTitle() throws Exception {
		String body = """
				{
				  "title": "",
				  "description": "Employee clicked a link",
				  "type": "PHISHING",
				  "severity": "HIGH"
				}
				""";

		mockMvc.perform(post("/api/incidents")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("Validation failed"))
				.andExpect(jsonPath("$.errors.title").exists());
	}
	@Test
	void rejectsUnknownSeverity() throws Exception {
		String body = """
				{
				  "title": "Phishing email",
				  "description": "Employee clicked a link",
				  "type": "PHISHING",
				  "severity": "SUPERHIGH"
				}
				""";

		mockMvc.perform(post("/api/incidents")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("Request body is missing or has an invalid value"));
	}
}