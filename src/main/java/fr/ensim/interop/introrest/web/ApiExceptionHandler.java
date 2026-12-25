package fr.ensim.interop.introrest.web;

import fr.ensim.interop.introrest.ExternalServiceException;
import fr.ensim.interop.introrest.joke.InvalidJokeException;
import fr.ensim.interop.introrest.joke.JokeNotFoundException;
import fr.ensim.interop.introrest.weather.CityNotFoundException;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Turns exceptions into HTTP status codes, in one place for all the controllers. */
@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler({JokeNotFoundException.class, CityNotFoundException.class})
	ProblemDetail notFound(RuntimeException e) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
	}

	/** 502 means: this application works, but a service behind it does not. */
	@ExceptionHandler(ExternalServiceException.class)
	ProblemDetail externalServiceFailed(ExternalServiceException e) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, e.getMessage());
	}

	@Override
	protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException e,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		if (NestedExceptionUtils.getMostSpecificCause(e) instanceof InvalidJokeException invalid) {
			return handleExceptionInternal(e, ProblemDetail.forStatusAndDetail(status, invalid.getMessage()),
					headers, status, request);
		}
		return super.handleHttpMessageNotReadable(e, headers, status, request);
	}
}
