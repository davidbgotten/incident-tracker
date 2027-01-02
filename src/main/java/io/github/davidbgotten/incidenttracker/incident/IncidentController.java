package io.github.davidbgotten.incidenttracker.incident;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PatchMapping;
import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

	private final IncidentService service;

	public IncidentController(IncidentService service) {
		this.service = service;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public IncidentResponse create(@Valid @RequestBody CreateIncidentRequest request) {
		Incident incident = service.create(
				request.title(),
				request.description(),
				request.type(),
				request.severity()
		);
		return IncidentResponse.from(incident);
	}

	@GetMapping("/{id}")
	public IncidentResponse get(@PathVariable Long id) {
		Incident incident = service.get(id);
		return IncidentResponse.from(incident);
	}

	@PatchMapping("/{id}/status")
	public IncidentResponse changeStatus(
		@PathVariable Long id, @Valid @RequestBody ChangeStatusRequest request) {
		Incident incident = service.changeStatus(id, request.status());
		return IncidentResponse.from(incident);
	}

	@GetMapping
	public List<IncidentResponse> list(
			@RequestParam(required = false) IncidentStatus status,
			@RequestParam(required = false) Severity severity,
			@RequestParam(required = false) IncidentType type) {
		return service.list(status, severity, type).stream()
				.map(IncidentResponse::from)
				.toList();
	}
}