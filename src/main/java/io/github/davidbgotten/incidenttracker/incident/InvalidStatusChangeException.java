package io.github.davidbgotten.incidenttracker.incident;

public class InvalidStatusChangeException extends RuntimeException {

	public InvalidStatusChangeException(IncidentStatus from, IncidentStatus to) {
		super("Cannot change status from " + from + " to " + to);
	}
}