package io.github.davidbgotten.incidenttracker.incident;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;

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
	@Autowired
	private IncidentRepository repository;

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

	@Test
	void changesStatus() throws Exception {
		Incident incident = repository.save(new Incident(
				"Phishing email", "Employee clicked a link", IncidentType.PHISHING, Severity.HIGH));

		mockMvc.perform(patch("/api/incidents/" + incident.getId() + "/status")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"status\": \"IN_PROGRESS\"}"))
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/incidents/" + incident.getId()))
				.andExpect(jsonPath("$.status").value("IN_PROGRESS"));
	}

	@Test
	void rejectsInvalidStatusChange() throws Exception {
		Incident incident = repository.save(new Incident(
				"Phishing email", "Employee clicked a link", IncidentType.PHISHING, Severity.HIGH));

		mockMvc.perform(patch("/api/incidents/" + incident.getId() + "/status")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"status\": \"RESOLVED\"}"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("Cannot change status from NEW to RESOLVED"));
	}

	@Test
	void filtersIncidents() throws Exception {
		repository.save(new Incident(
				"Encrypted files", "Files on a server were encrypted", IncidentType.RANSOMWARE, Severity.LOW));
		repository.save(new Incident(
				"Phishing email", "Employee clicked a link", IncidentType.PHISHING, Severity.LOW));

		mockMvc.perform(get("/api/incidents?type=RANSOMWARE&severity=LOW"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].title").value("Encrypted files"));
	}

	@Test
	void rejectsUnknownFilterValue() throws Exception {
		mockMvc.perform(get("/api/incidents?severity=SUPERHIGH"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("Invalid value for severity"));
	}
}