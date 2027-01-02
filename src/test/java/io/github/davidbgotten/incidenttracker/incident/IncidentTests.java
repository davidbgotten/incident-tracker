package io.github.davidbgotten.incidenttracker.incident;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class IncidentTests {

	private final Incident incident = new Incident(
			"Phishing email", "Employee clicked a link", IncidentType.PHISHING, Severity.HIGH);

	@Test
	void changesStatusWhenAllowed() {
		incident.changeStatus(IncidentStatus.IN_PROGRESS);

		assertThat(incident.getStatus()).isEqualTo(IncidentStatus.IN_PROGRESS);
	}

	@Test
	void keepsStatusWhenChangeIsNotAllowed() {
		assertThatThrownBy(() -> incident.changeStatus(IncidentStatus.RESOLVED))
				.isInstanceOf(InvalidStatusChangeException.class)
				.hasMessage("Cannot change status from NEW to RESOLVED");

		assertThat(incident.getStatus()).isEqualTo(IncidentStatus.NEW);
	}
}