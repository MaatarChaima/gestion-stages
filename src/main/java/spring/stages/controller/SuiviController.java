package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.validation.Valid;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;
import spring.stages.model.Statut;
import spring.stages.service.LivrableService;
import spring.stages.service.StageService;
import spring.stages.service.SuiviService;
import spring.stages.service.TacheService;

// Espace de l'enseignant encadrant (authentication.getName() = login de l'enseignant connecté)
@Controller
@RequestMapping("/suivi")
@Secured("ROLE_ENSEIGNANT")
public class SuiviController {
	@Autowired
	private StageService stageService;
	@Autowired
	private SuiviService suiviService;
	@Autowired
	private TacheService tacheService;
	@Autowired
	private LivrableService livrableService;

	// Etudiants affectés à l'enseignant
	@GetMapping("/index")
	public String index(Model model, Authentication authentication) {
		model.addAttribute("stages", stageService.getStagesEnseignant(authentication.getName()));
		return "mesEtudiants";
	}

	// Page de suivi d'un stage
	@GetMapping("/stage")
	public String stage(Model model, Long id, Authentication authentication) {
		Stage stage = stageService.getStageEnseignant(id, authentication.getName());
		model.addAttribute("stage", stage);
		// listes triées par les méthodes requêtes (les plus récents en premier)
		model.addAttribute("reunions", suiviService.getReunions(stage));
		model.addAttribute("observations", suiviService.getObservations(stage));
		model.addAttribute("livrables", livrableService.getLivrables(stage));
		model.addAttribute("statuts", Statut.values()); // colonnes du tableau
		return "suivi";
	}

	// ---------- Phases et tâches ----------

	@PostMapping("/saveEtape")
	public String saveEtape(Long id, String titre, Long idStage, Authentication authentication) {
		tacheService.saveEtape(id, titre, idStage, authentication.getName());
		return "redirect:stage?id=" + idStage;
	}

	@PostMapping("/saveTache")
	public String saveTache(Long id, String titre, Long idEtape, Long idStage, Authentication authentication) {
		tacheService.saveTache(id, titre, idEtape, authentication.getName());
		return "redirect:stage?id=" + idStage;
	}

	@PostMapping("/deleteEtape")
	public String deleteEtape(Long id, Long idStage, Authentication authentication) {
		tacheService.deleteEtape(id, authentication.getName());
		return "redirect:stage?id=" + idStage;
	}

	@PostMapping("/deleteTache")
	public String deleteTache(Long id, Long idStage, Authentication authentication) {
		tacheService.deleteTache(id, authentication.getName());
		return "redirect:stage?id=" + idStage;
	}

	@PostMapping("/validerTache")
	public String validerTache(Long id, Long idStage, Authentication authentication) {
		tacheService.valider(id, authentication.getName());
		return "redirect:stage?id=" + idStage;
	}

	@PostMapping("/corrigerTache")
	public String corrigerTache(Long id, String commentaire, Long idStage, Authentication authentication) {
		tacheService.corriger(id, commentaire, authentication.getName());
		return "redirect:stage?id=" + idStage;
	}

	// ---------- Observations et réunions ----------

	@PostMapping("/saveObservation")
	public String saveObservation(String contenu, String recommandation, Long idStage,
			Authentication authentication) {
		suiviService.ajouterObservation(contenu, recommandation, idStage, authentication.getName());
		return "redirect:stage?id=" + idStage;
	}

	@GetMapping("/formReunion")
	public String formReunion(Model model, Long idStage, Authentication authentication) {
		return afficherFormReunion(model, new Reunion(), idStage, authentication);
	}

	// Formulaire de réunion : le stage donne les dates permises (du début à la fin du stage)
	private String afficherFormReunion(Model model, Reunion reunion, Long idStage, Authentication authentication) {
		model.addAttribute("reunion", reunion);
		model.addAttribute("idStage", idStage);
		model.addAttribute("stage", stageService.getStageEnseignant(idStage, authentication.getName()));
		return "formReunion";
	}

	@GetMapping("/editReunion")
	public String editReunion(Model model, Long id, Authentication authentication) {
		Reunion reunion = suiviService.getReunion(id, authentication.getName());
		return afficherFormReunion(model, reunion, reunion.getStage().getId(), authentication);
	}

	@PostMapping("/saveReunion")
	public String saveReunion(Model model, @Valid Reunion reunion, BindingResult bindingResult, Long idStage,
			Authentication authentication) {
		if (bindingResult.hasErrors())
			return afficherFormReunion(model, reunion, idStage, authentication);
		try {
			suiviService.saveReunion(reunion, idStage, authentication.getName());
		} catch (IllegalStateException e) {
			// date en dehors de la période du stage (vérifiée par SuiviService)
			bindingResult.rejectValue("dateReunion", "periode", e.getMessage());
			return afficherFormReunion(model, reunion, idStage, authentication);
		}
		return "redirect:stage?id=" + idStage;
	}

	@GetMapping("/deleteReunion")
	public String deleteReunion(Long id, Authentication authentication) {
		Long idStage = suiviService.deleteReunion(id, authentication.getName());
		return "redirect:stage?id=" + idStage;
	}
}
