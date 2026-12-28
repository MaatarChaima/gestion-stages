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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import spring.stages.model.Entreprise;
import spring.stages.service.EntrepriseService;

@Controller
@RequestMapping("/entreprise")
@Secured("ROLE_ADMIN")
public class EntrepriseController {
	@Autowired
	private EntrepriseService entrepriseService;

	@GetMapping("/index")
	public String index(Model model) {
		model.addAttribute("entreprises", entrepriseService.findAll());
		return "entreprises";
	}

	@GetMapping("/form")
	public String form(Model model) {
		model.addAttribute("entreprise", new Entreprise());
		return "formEntreprise";
	}

	@GetMapping("/edit")
	public String edit(Model model, Long id) {
		model.addAttribute("entreprise", entrepriseService.findById(id));
		return "formEntreprise";
	}

	// Ajout et modification (save fait une mise à jour si l'id existe)
	@PostMapping("/save")
	public String save(@Valid Entreprise entreprise, BindingResult bindingResult) {
		if (bindingResult.hasErrors())
			return "formEntreprise";
		entrepriseService.save(entreprise);
		return "redirect:index";
	}

	@GetMapping("/delete")
	public String delete(Long id, RedirectAttributes attributs) {
		try {
			entrepriseService.delete(id);
		} catch (DataIntegrityViolationException e) {
			attributs.addFlashAttribute("erreur", "Suppression impossible : cette entreprise accueille un stage");
		}
		return "redirect:index";
	}
}
