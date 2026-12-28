package spring.stages.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import spring.stages.model.Etape;
import spring.stages.model.Stage;
import spring.stages.model.Statut;
import spring.stages.model.Tache;
import spring.stages.repository.EtapeRepository;
import spring.stages.repository.TacheRepository;

// Phases (étapes) et tâches d'un stage
@Service
public class TacheService {
	@Autowired
	private StageService stageService;
	@Autowired
	private EtapeRepository etapeRepos;
	@Autowired
	private TacheRepository tacheRepos;

	// ---------- Etudiant et enseignant ----------

	// Ajouter une étape (id = null) ou modifier son titre
	public void saveEtape(Long id, String titre, Long idStage, String username) {
		Etape etape = id == null ? new Etape(titre, stageService.findById(idStage)) : getEtape(id, username);
		verifierAcces(etape.getStage(), username);
		etape.setTitre(titre);
		etape.setNouveau(!estEtudiant(etape.getStage(), username));
		etapeRepos.save(etape);
	}

	// Ajouter une tâche (id = null) ou modifier son titre
	public void saveTache(Long id, String titre, Long idEtape, String username) {
		Tache tache = id == null ? new Tache(titre, getEtape(idEtape, username)) : getTache(id, username);
		verifierNonValidee(tache);
		tache.setTitre(titre);
		tache.setNouveau(!estEtudiant(tache.getEtape().getStage(), username));
		tacheRepos.save(tache);
	}

	public void deleteEtape(Long id, String username) {
		etapeRepos.delete(getEtape(id, username));
	}

	public void deleteTache(Long id, String username) {
		tacheRepos.delete(getTache(id, username));
	}

	// ---------- Etudiant ----------

	// L'étudiant fait avancer sa tâche jusqu'à la revue
	public void changerStatut(Long id, Statut statut, String username) {
		Tache tache = getTache(id, username);
		verifierNonValidee(tache);
		if (statut == Statut.VALIDE || statut == Statut.CORRECTION)
			throw new IllegalStateException("Seul votre encadrant peut valider ou corriger une tâche");
		if (tache.getStatut() == Statut.CORRECTION && statut != Statut.EN_COURS)
			throw new IllegalStateException("Reprenez d'abord la tâche à corriger");
		tache.setStatut(statut);
		tacheRepos.save(tache);
	}

	// ---------- Enseignant (tâches en revue seulement) ----------

	public void valider(Long id, String username) {
		Tache tache = getTache(id, username);
		verifierEnRevue(tache);
		tache.setStatut(Statut.VALIDE);
		tache.setNouveau(true);
		tache.setCommentaire(null);
		tacheRepos.save(tache);
	}

	public void corriger(Long id, String commentaire, String username) {
		Tache tache = getTache(id, username);
		verifierEnRevue(tache);
		tache.setStatut(Statut.CORRECTION);
		tache.setNouveau(true);
		tache.setCommentaire(commentaire);
		tacheRepos.save(tache);
	}

	// ---------- Vérifications ----------

	public Etape getEtape(Long id, String username) {
		Etape etape = etapeRepos.findById(id).get();
		verifierAcces(etape.getStage(), username);
		return etape;
	}

	public Tache getTache(Long id, String username) {
		Tache tache = tacheRepos.findById(id).get();
		verifierAcces(tache.getEtape().getStage(), username);
		return tache;
	}

	// Le stage doit être celui de l'étudiant connecté ou encadré par l'enseignant connecté
	private void verifierAcces(Stage stage, String username) {
		boolean encadrant = stage.getEnseignant() != null
				&& stage.getEnseignant().getUser().getUsername().equals(username);
		if (!estEtudiant(stage, username) && !encadrant)
			throw new AccessDeniedException("Ce stage n'est pas le vôtre");
	}

	private boolean estEtudiant(Stage stage, String username) {
		return stage.getEtudiant().getUser().getUsername().equals(username);
	}

	private void verifierEnRevue(Tache tache) {
		if (tache.getStatut() != Statut.EN_REVUE)
			throw new IllegalStateException("Cette tâche n'est pas en revue");
	}

	private void verifierNonValidee(Tache tache) {
		if (tache.getStatut() == Statut.VALIDE)
			throw new IllegalStateException("Cette tâche est déjà validée");
	}
}
