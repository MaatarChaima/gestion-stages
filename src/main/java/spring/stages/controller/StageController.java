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

import jakarta.validation.Valid;
import spring.stages.model.Stage;
import spring.stages.service.EnseignantService;
import spring.stages.service.EntrepriseService;
import spring.stages.service.EtudiantService;
import spring.stages.service.StageService;

@Controller
@RequestMapping("/stage")
@Secured("ROLE_ADMIN")
public class StageController {
	@Autowired
	private StageService stageService;
	@Autowired
	private EtudiantService etudiantService;
	@Autowired
	private EnseignantService enseignantService;
	@Autowired
	private EntrepriseService entrepriseService;

	@GetMapping("/index")
	public String index(Model model) {
		model.addAttribute("stages", stageService.findAll());
		// liste des enseignants pour le select d'affectation
		model.addAttribute("enseignants", enseignantService.findAll());
		return "stages";
	}

	@GetMapping("/form")
	public String form(Model model, Long idEtudiant) {
		Stage stage = new Stage();
		// étudiant déjà choisi depuis la page des statistiques
		if (idEtudiant != null)
			stage.setEtudiant(etudiantService.findById(idEtudiant));
		return afficherForm(model, stage);
	}

	@GetMapping("/edit")
	public String edit(Model model, Long id) {
		return afficherForm(model, stageService.findById(id));
	}

	@PostMapping("/save")
	public String save(Model model, @Valid Stage stage, BindingResult bindingResult) {
		if (bindingResult.hasErrors())
			return afficherForm(model, stage);
		try {
			stageService.save(stage);
		} catch (IllegalStateException e) {
			// date de fin avant la date de début (vérifiée par StageService)
			bindingResult.rejectValue("dateFin", "date", e.getMessage());
			return afficherForm(model, stage);
		} catch (DataIntegrityViolationException e) {
			// @OneToOne : un étudiant ne peut pas avoir deux stages
			bindingResult.rejectValue("etudiant", "etudiant", "Cet étudiant a déjà un stage");
			return afficherForm(model, stage);
		}
		return "redirect:index";
	}

	@GetMapping("/delete")
	public String delete(Long id) {
		stageService.delete(id);
		return "redirect:index";
	}

	// Affecter un enseignant à l'étudiant du stage
	@PostMapping("/affecter")
	public String affecter(Long idStage, Long idEnseignant) {
		stageService.affecter(idStage, idEnseignant);
		return "redirect:index";
	}

	@GetMapping("/statistiques")
	public String statistiques(Model model) {
		model.addAttribute("nbreStages", stageService.compter());
		model.addAttribute("sansEncadrant", stageService.trouverSansEncadrant());
		model.addAttribute("sansStage", etudiantService.trouverSansStage());
		model.addAttribute("parEntreprise", stageService.compterParEntreprise());
		model.addAttribute("parEnseignant", stageService.compterParEnseignant());
		model.addAttribute("stages", stageService.findAll());
		return "statistiques";
	}

	// Formulaire avec ses deux listes déroulantes
	private String afficherForm(Model model, Stage stage) {
		model.addAttribute("stage", stage);
		model.addAttribute("etudiants", etudiantService.findAll());
		model.addAttribute("entreprises", entrepriseService.findAll());
		return "formStage";
	}
}
