package io.github.davidbgotten.incidenttracker.incident;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.davidbgotten.incidenttracker.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class IncidentRepositoryTests {

	@Autowired
	private IncidentRepository repository;

	@Test
	void savesAndFindsIncident() {
		Incident incident = new Incident("Phishing email", "Employee clicked a link",
				IncidentType.PHISHING, Severity.HIGH);

		Incident saved = repository.save(incident);
		Incident found = repository.findById(saved.getId()).orElseThrow();

		assertThat(found.getTitle()).isEqualTo("Phishing email");
		assertThat(found.getSeverity()).isEqualTo(Severity.HIGH);
		assertThat(found.getStatus()).isEqualTo(IncidentStatus.NEW);
	}
}