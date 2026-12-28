package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import spring.stages.model.Enseignant;
import spring.stages.service.EnseignantService;

@Controller
@RequestMapping("/enseignant")
@Secured("ROLE_ADMIN")
public class EnseignantController {
	@Autowired
	private EnseignantService enseignantService;

	@GetMapping("/index")
	public String index(Model model) {
		model.addAttribute("enseignants", enseignantService.findAll());
		return "enseignants";
	}

	@GetMapping("/form")
	public String form(Model model) {
		model.addAttribute("enseignant", new Enseignant());
		return "formEnseignant";
	}

	@PostMapping("/save")
	public String save(Model model, @Valid Enseignant enseignant, BindingResult bindingResult,
			@RequestParam String username, @RequestParam String password) {
		if (bindingResult.hasErrors())
			return "formEnseignant";
		try {
			enseignantService.ajouter(enseignant, username, password);
		} catch (IllegalArgumentException e) {
			// login vide ou déjà utilisé
			model.addAttribute("erreur", e.getMessage());
			return "formEnseignant";
		}
		return "redirect:index";
	}

	@GetMapping("/edit")
	public String edit(Model model, Long id) {
		model.addAttribute("enseignant", enseignantService.findById(id));
		return "formEnseignant";
	}

	@PostMapping("/update")
	public String update(@Valid Enseignant enseignant, BindingResult bindingResult) {
		if (bindingResult.hasErrors())
			return "formEnseignant";
		enseignantService.modifier(enseignant);
		return "redirect:index";
	}

	@GetMapping("/delete")
	public String delete(Long id, RedirectAttributes attributs) {
		try {
			enseignantService.delete(id);
		} catch (DataIntegrityViolationException e) {
			attributs.addFlashAttribute("erreur", "Suppression impossible : cet enseignant encadre un stage");
		}
		return "redirect:index";
	}
}
