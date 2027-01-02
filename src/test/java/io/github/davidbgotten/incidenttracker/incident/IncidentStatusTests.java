package io.github.davidbgotten.incidenttracker.incident;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class IncidentStatusTests {

	@Test
	void inProgressCannotSkipResolved() {
		assertThat(IncidentStatus.IN_PROGRESS.canChangeTo(IncidentStatus.RESOLVED)).isTrue();
		assertThat(IncidentStatus.IN_PROGRESS.canChangeTo(IncidentStatus.CLOSED)).isFalse();
	}

	@Test
	void resolvedCanBeReopened() {
		assertThat(IncidentStatus.RESOLVED.canChangeTo(IncidentStatus.CLOSED)).isTrue();
		assertThat(IncidentStatus.RESOLVED.canChangeTo(IncidentStatus.IN_PROGRESS)).isTrue();
	}
}