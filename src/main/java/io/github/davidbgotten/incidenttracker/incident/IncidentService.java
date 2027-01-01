package io.github.davidbgotten.incidenttracker.incident;

import org.springframework.stereotype.Service;

@Service
public class IncidentService {

	private final IncidentRepository repository;

	public IncidentService(IncidentRepository repository) {
		this.repository = repository;
	}

	public Incident create(String title, String description, IncidentType type, Severity severity) {
        Incident incident = new Incident(title, description, type, severity);
        return repository.save(incident);
	}

	public Incident get(Long id) {
		return repository.findById(id)
				.orElseThrow(() -> new IncidentNotFoundException(id));
	}
}