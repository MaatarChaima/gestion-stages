package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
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
import spring.stages.model.Etudiant;
import spring.stages.service.EtudiantService;

@Controller
@RequestMapping("/etudiant")
@Secured("ROLE_ADMIN")
public class EtudiantController {
	@Autowired // pour l'injection de dépendances
	private EtudiantService etudiantService;

	@GetMapping("/index")
	public String index(Model model, @RequestParam(name = "page", defaultValue = "0") int p,
			@RequestParam(name = "motCle", defaultValue = "") String mc,
			@RequestParam(name = "classe", defaultValue = "") String classe,
			@RequestParam(name = "tri", defaultValue = "id") String tri, // les plus récents en premier
			@RequestParam(name = "sens", defaultValue = "desc") String sens) {
		Page<Etudiant> pg = etudiantService.chercher(mc, classe, p, tri, sens);
		model.addAttribute("pageEtudiants", pg);
		model.addAttribute("motCle", mc);
		model.addAttribute("classe", classe);
		model.addAttribute("tri", tri);
		model.addAttribute("sens", sens);
		model.addAttribute("classes", etudiantService.listerClasses());
		return "etudiants";
	}

	@GetMapping("/form")
	public String form(Model model) {
		model.addAttribute("etudiant", new Etudiant());
		return "formEtudiant";
	}

	@PostMapping("/save")
	public String save(Model model, @Valid Etudiant etudiant, BindingResult bindingResult,
			@RequestParam String username, @RequestParam String password) {
		if (bindingResult.hasErrors())
			return "formEtudiant";
		try {
			etudiantService.ajouter(etudiant, username, password);
		} catch (IllegalArgumentException e) {
			// login vide ou déjà utilisé
			model.addAttribute("erreur", e.getMessage());
			return "formEtudiant";
		}
		return "redirect:index";
	}

	@GetMapping("/edit")
	public String edit(Model model, Long id) {
		model.addAttribute("etudiant", etudiantService.findById(id));
		return "formEtudiant";
	}

	@PostMapping("/update")
	public String update(@Valid Etudiant etudiant, BindingResult bindingResult) {
		if (bindingResult.hasErrors())
			return "formEtudiant";
		etudiantService.modifier(etudiant);
		return "redirect:index";
	}

	@GetMapping("/delete")
	public String delete(Long id, RedirectAttributes attributs) {
		try {
			etudiantService.delete(id);
		} catch (DataIntegrityViolationException e) {
			// la clé étrangère de la table stage bloque la suppression
			attributs.addFlashAttribute("erreur", "Suppression impossible : cet étudiant a un stage");
		}
		return "redirect:index";
	}
}
