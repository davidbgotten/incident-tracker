package io.github.davidbgotten.incidenttracker.incident;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import org.springframework.data.domain.Sort;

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

	@Transactional
	public Incident changeStatus(Long id, IncidentStatus next) {
		Incident incident = get(id);
		incident.changeStatus(next);
		return incident;
	}

	public List<Incident> list() {
		return repository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
	}
}