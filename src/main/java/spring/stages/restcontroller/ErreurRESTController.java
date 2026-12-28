package spring.stages.restcontroller;

import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Gestion des erreurs du service web : renvoie un message en JSON
@RestControllerAdvice("spring.stages.restcontroller")
public class ErreurRESTController {

	// Données non valides (400)
	@ExceptionHandler(MethodArgumentNotValidException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public Map<String, String> nonValide(MethodArgumentNotValidException e) {
		return Map.of("message", e.getFieldError().getDefaultMessage());
	}

	// Opération refusée par une règle du métier (400)
	@ExceptionHandler(IllegalStateException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public Map<String, String> refusee(IllegalStateException e) {
		return Map.of("message", e.getMessage());
	}

	// Elément introuvable (404)
	@ExceptionHandler(NoSuchElementException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public Map<String, String> introuvable(NoSuchElementException e) {
		return Map.of("message", e.getMessage());
	}
}
