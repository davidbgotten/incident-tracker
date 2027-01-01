package io.github.davidbgotten.incidenttracker.incident;

public class IncidentNotFoundException extends RuntimeException {

	public IncidentNotFoundException(Long id) {
		super("Incident " + id + " was not found");
	}
}