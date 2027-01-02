package io.github.davidbgotten.incidenttracker.incident;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "incidents")
public class Incident {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String title;

	private String description;

	@Enumerated(EnumType.STRING)
	private IncidentType type;

	@Enumerated(EnumType.STRING)
	private Severity severity;

	@Enumerated(EnumType.STRING)
	private IncidentStatus status;

	private Instant createdAt;

	private Instant updatedAt;

	protected Incident() {
		// required by JPA
	}

	public Incident(String title, String description, IncidentType type, Severity severity) {
		this.title = title;
		this.description = description;
		this.type = type;
		this.severity = severity;
		this.status = IncidentStatus.NEW;

		Instant now = Instant.now();
		this.createdAt = now;
		this.updatedAt = now;
	}

	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getDescription() {
		return description;
	}

	public IncidentType getType() {
		return type;
	}

	public Severity getSeverity() {
		return severity;
	}

	public IncidentStatus getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public void changeStatus(IncidentStatus next) {
	if (!status.canChangeTo(next)) {
		throw new InvalidStatusChangeException(status, next);
	}
	this.status = next;
	this.updatedAt = Instant.now();
	}
}