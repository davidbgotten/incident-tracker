package io.github.davidbgotten.incidenttracker.error;

import io.github.davidbgotten.incidenttracker.incident.IncidentNotFoundException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;
import io.github.davidbgotten.incidenttracker.incident.InvalidStatusChangeException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(IncidentNotFoundException.class)
	public ProblemDetail handleNotFound(IncidentNotFoundException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
		Map<String, String> errors = new LinkedHashMap<>();
		for (FieldError error : exception.getBindingResult().getFieldErrors()) {
			errors.put(error.getField(), error.getDefaultMessage());
		}

		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.BAD_REQUEST, "Validation failed");
		problem.setProperty("errors", errors);
		return problem;
	}
    @ExceptionHandler(HttpMessageNotReadableException.class)
	public ProblemDetail handleUnreadableBody(HttpMessageNotReadableException exception) {
		return ProblemDetail.forStatusAndDetail(
				HttpStatus.BAD_REQUEST, "Request body is missing or has an invalid value");
	}

	@ExceptionHandler(InvalidStatusChangeException.class)
	public ProblemDetail handleInvalidStatusChange(InvalidStatusChangeException exception) {
		return ProblemDetail.forStatusAndDetail(
				HttpStatus.CONFLICT, exception.getMessage());
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ProblemDetail handleInvalidParameter(MethodArgumentTypeMismatchException exception) {
		return ProblemDetail.forStatusAndDetail(
				HttpStatus.BAD_REQUEST, "Invalid value for " + exception.getName());
	}
}