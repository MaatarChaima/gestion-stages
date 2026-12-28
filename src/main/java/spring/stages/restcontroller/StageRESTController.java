package spring.stages.restcontroller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import spring.stages.dto.EntrepriseDTO;
import spring.stages.dto.EtapeDTO;
import spring.stages.dto.LivrableDTO;
import spring.stages.dto.ModifStageDTO;
import spring.stages.dto.ObservationDTO;
import spring.stages.dto.ProfilDTO;
import spring.stages.dto.ReunionDTO;
import spring.stages.dto.StageDTO;
import spring.stages.dto.TacheDTO;
import spring.stages.model.Entreprise;
import spring.stages.model.Etape;
import spring.stages.model.Livrable;
import spring.stages.model.Observation;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;
import spring.stages.model.Statut;
import spring.stages.service.EntrepriseService;
import spring.stages.service.EtudiantService;
import spring.stages.service.LivrableService;
import spring.stages.service.NouveauteService;
import spring.stages.service.StageService;
import spring.stages.service.SuiviService;
import spring.stages.service.TacheService;

// Service web de l'étudiant stagiaire : le login vient du jeton JWT
@RestController
@RequestMapping("/api") // http://localhost:8080/api
@Secured("ROLE_ETUDIANT")
public class StageRESTController {
	@Autowired
	private StageService stageService;
	@Autowired
	private EtudiantService etudiantService;
	@Autowired
	private EntrepriseService entrepriseService;
	@Autowired
	private TacheService tacheService;
	@Autowired
	private LivrableService livrableService;
	@Autowired
	private SuiviService suiviService;
	@Autowired
	private NouveauteService nouveauteService;

	// Nom et email de l'étudiant
	// http://localhost:8080/api/profil (GET)
	@GetMapping("/profil")
	public ProfilDTO getProfil(Authentication authentication) {
		return new ProfilDTO(etudiantService.findByUsername(authentication.getName()));
	}

	// Modifier son email
	// http://localhost:8080/api/profil (PUT)
	@PutMapping("/profil")
	public ProfilDTO modifierEmail(@Valid @RequestBody ProfilDTO profil, Authentication authentication) {
		return new ProfilDTO(etudiantService.modifierEmail(profil.getEmail(), authentication.getName()));
	}

	// Informations du stage
	// http://localhost:8080/api/stage (GET)
	@GetMapping("/stage")
	public StageDTO getStage(Authentication authentication) {
		return new StageDTO(monStage(authentication));
	}

	// Modifier le sujet, l'entreprise ou la période
	// http://localhost:8080/api/stage (PUT)
	@PutMapping("/stage")
	public void modifierStage(@Valid @RequestBody ModifStageDTO dto, Authentication authentication) {
		stageService.modifier(dto, authentication.getName());
	}

	// Entreprises à choisir
	// http://localhost:8080/api/entreprises (GET)
	@GetMapping("/entreprises")
	public List<EntrepriseDTO> getEntreprises() {
		List<EntrepriseDTO> liste = new ArrayList<EntrepriseDTO>();
		for (Entreprise e : entrepriseService.findAll())
			liste.add(new EntrepriseDTO(e));
		return liste;
	}

	// ---------- Nouveautés de l'encadrant ----------

	// http://localhost:8080/api/nouveautes (GET)
	@GetMapping("/nouveautes")
	public Map<String, Integer> getNouveautes(Authentication authentication) {
		return nouveauteService.compter(monStage(authentication));
	}

	// http://localhost:8080/api/nouveautes/taches (PUT)
	@PutMapping("/nouveautes/taches")
	public void tachesVues(Authentication authentication) {
		nouveauteService.marquerTachesVues(monStage(authentication));
	}

	// http://localhost:8080/api/nouveautes/stage (PUT)
	@PutMapping("/nouveautes/stage")
	public void stageVu(Authentication authentication) {
		nouveauteService.marquerStageVu(monStage(authentication));
	}

	// ---------- Phases (étapes) et tâches ----------

	// Statuts possibles : {"A_FAIRE":"À faire", ...}
	// http://localhost:8080/api/statuts (GET)
	@GetMapping("/statuts")
	public Map<String, String> getStatuts() {
		Map<String, String> m = new LinkedHashMap<String, String>();
		for (Statut s : Statut.values())
			m.put(s.name(), s.getLibelle());
		return m;
	}

	// http://localhost:8080/api/etapes (GET)
	@GetMapping("/etapes")
	public List<EtapeDTO> getEtapes(Authentication authentication) {
		List<EtapeDTO> liste = new ArrayList<EtapeDTO>();
		for (Etape e : monStage(authentication).getEtapes())
			liste.add(new EtapeDTO(e));
		return liste;
	}

	// http://localhost:8080/api/etapes (POST)
	@PostMapping("/etapes")
	public void ajouterEtape(@Valid @RequestBody EtapeDTO dto, Authentication authentication) {
		tacheService.saveEtape(null, dto.getTitre(), monStage(authentication).getId(), authentication.getName());
	}

	// http://localhost:8080/api/etapes/{id} (PUT)
	@PutMapping("/etapes/{id}")
	public void modifierEtape(@PathVariable Long id, @Valid @RequestBody EtapeDTO dto, Authentication authentication) {
		tacheService.saveEtape(id, dto.getTitre(), null, authentication.getName());
	}

	// http://localhost:8080/api/etapes/{id} (DELETE)
	@DeleteMapping("/etapes/{id}")
	public void deleteEtape(@PathVariable Long id, Authentication authentication) {
		tacheService.deleteEtape(id, authentication.getName());
	}

	// http://localhost:8080/api/etapes/{id}/taches (POST)
	@PostMapping("/etapes/{id}/taches")
	public void ajouterTache(@PathVariable Long id, @Valid @RequestBody TacheDTO dto, Authentication authentication) {
		tacheService.saveTache(null, dto.getTitre(), id, authentication.getName());
	}

	// http://localhost:8080/api/taches/{id} (PUT)
	@PutMapping("/taches/{id}")
	public void modifierTache(@PathVariable Long id, @Valid @RequestBody TacheDTO dto, Authentication authentication) {
		tacheService.saveTache(id, dto.getTitre(), null, authentication.getName());
	}

	// Déclarer l'avancement d'une tâche
	// http://localhost:8080/api/taches/{id}/statut?statut=EN_COURS (PUT)
	@PutMapping("/taches/{id}/statut")
	public void changerStatut(@PathVariable Long id, @RequestParam Statut statut, Authentication authentication) {
		tacheService.changerStatut(id, statut, authentication.getName());
	}

	// http://localhost:8080/api/taches/{id} (DELETE)
	@DeleteMapping("/taches/{id}")
	public void deleteTache(@PathVariable Long id, Authentication authentication) {
		tacheService.deleteTache(id, authentication.getName());
	}

	// ---------- Réunions et observations ----------

	// http://localhost:8080/api/reunions (GET)
	@GetMapping("/reunions")
	public List<ReunionDTO> getReunions(Authentication authentication) {
		List<ReunionDTO> liste = new ArrayList<ReunionDTO>();
		for (Reunion r : suiviService.getReunions(monStage(authentication)))
			liste.add(new ReunionDTO(r));
		return liste;
	}

	// http://localhost:8080/api/observations (GET)
	@GetMapping("/observations")
	public List<ObservationDTO> getObservations(Authentication authentication) {
		List<ObservationDTO> liste = new ArrayList<ObservationDTO>();
		for (Observation o : suiviService.getObservations(monStage(authentication)))
			liste.add(new ObservationDTO(o));
		return liste;
	}

	// ---------- Livrables ----------

	// http://localhost:8080/api/livrables (GET)
	@GetMapping("/livrables")
	public List<LivrableDTO> getLivrables(Authentication authentication) {
		List<LivrableDTO> liste = new ArrayList<LivrableDTO>();
		for (Livrable l : livrableService.getLivrables(monStage(authentication)))
			liste.add(new LivrableDTO(l));
		return liste;
	}

	// Déposer un lien
	// http://localhost:8080/api/livrables (POST)
	@PostMapping("/livrables")
	public LivrableDTO ajouterLivrable(@Valid @RequestBody LivrableDTO dto, Authentication authentication) {
		return new LivrableDTO(livrableService.ajouter(dto.getTitre(), dto.getLien(), authentication.getName()));
	}

	// Modifier un livrable
	// http://localhost:8080/api/livrables/{id} (PUT)
	@PutMapping("/livrables/{id}")
	public LivrableDTO modifierLivrable(@PathVariable Long id, @Valid @RequestBody LivrableDTO dto,
			Authentication authentication) {
		return new LivrableDTO(livrableService.modifier(id, dto.getTitre(), dto.getLien(), authentication.getName()));
	}

	// http://localhost:8080/api/livrables/{id} (DELETE)
	@DeleteMapping("/livrables/{id}")
	public void deleteLivrable(@PathVariable Long id, Authentication authentication) {
		livrableService.delete(id, authentication.getName());
	}

	private Stage monStage(Authentication authentication) {
		return stageService.getStageEtudiant(authentication.getName());
	}
}
