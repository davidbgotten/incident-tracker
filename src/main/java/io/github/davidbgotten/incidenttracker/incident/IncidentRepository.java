package io.github.davidbgotten.incidenttracker.incident;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

	@Query("""
			select i from Incident i
			where (:status is null or i.status = :status)
			  and (:severity is null or i.severity = :severity)
			  and (:type is null or i.type = :type)
			order by i.createdAt desc
			""")
	List<Incident> search(IncidentStatus status, Severity severity, IncidentType type);
}