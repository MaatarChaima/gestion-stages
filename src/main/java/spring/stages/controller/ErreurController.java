package spring.stages.controller;

import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import jakarta.validation.ConstraintViolationException;

// Gestion des erreurs des pages web (SSR) : affiche la vue error.html
@ControllerAdvice("spring.stages.controller")
public class ErreurController {

	@ExceptionHandler(NoSuchElementException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public String introuvable(Model model) {
		model.addAttribute("status", 404);
		return "error";
	}

	@ExceptionHandler({ ConstraintViolationException.class, IllegalStateException.class })
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public String nonValide(Model model) {
		model.addAttribute("status", 400);
		return "error";
	}
}
