package spring.stages.service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import spring.stages.dto.ModifStageDTO;
import spring.stages.model.Stage;
import spring.stages.repository.EnseignantRepository;
import spring.stages.repository.EntrepriseRepository;
import spring.stages.repository.StageRepository;

@Service
public class StageService {
	@Autowired
	private StageRepository stageRepos;
	@Autowired
	private EnseignantRepository enseignantRepos;
	@Autowired
	private EntrepriseRepository entrepriseRepos;

	public List<Stage> findAll() {
		return stageRepos.findAllByOrderByIdDesc(); // les plus récents en premier
	}

	public Stage findById(Long id) {
		return stageRepos.findById(id).get();
	}

	// Ajouter ou modifier un stage (la modification garde l'encadrant déjà affecté)
	public void save(Stage stage) {
		verifierDates(stage.getDateDebut(), stage.getDateFin());
		if (stage.getId() != null)
			stage.setEnseignant(findById(stage.getId()).getEnseignant());
		stageRepos.save(stage);
	}

	public void delete(Long id) {
		stageRepos.deleteById(id);
	}

	// Affecter un enseignant à l'étudiant du stage
	public void affecter(Long idStage, Long idEnseignant) {
		Stage stage = findById(idStage);
		stage.setEnseignant(enseignantRepos.findById(idEnseignant).get());
		stageRepos.save(stage);
	}

	// Stages encadrés par l'enseignant connecté
	public List<Stage> getStagesEnseignant(String username) {
		return stageRepos.findByEnseignantUserUsername(username);
	}

	// Un stage précis, seulement si l'enseignant connecté l'encadre
	public Stage getStageEnseignant(Long idStage, String username) {
		for (Stage s : getStagesEnseignant(username)) {
			if (s.getId().equals(idStage))
				return s;
		}
		throw new AccessDeniedException("Vous n'encadrez pas ce stage");
	}

	// Stage de l'étudiant connecté
	public Stage getStageEtudiant(String username) {
		Optional<Stage> stage = stageRepos.findByEtudiantUserUsername(username);
		if (stage.isEmpty())
			throw new NoSuchElementException("Aucun stage ne vous est affecté");
		return stage.get();
	}

	// L'étudiant modifie le sujet, l'entreprise et la période de son stage
	public void modifier(ModifStageDTO dto, String username) {
		verifierDates(dto.getDateDebut(), dto.getDateFin());
		Stage stage = getStageEtudiant(username);
		stage.setSujet(dto.getSujet());
		stage.setEntreprise(entrepriseRepos.findById(dto.getIdEntreprise()).get());
		stage.setDateDebut(dto.getDateDebut());
		stage.setDateFin(dto.getDateFin());
		stageRepos.save(stage);
	}

	private void verifierDates(LocalDate debut, LocalDate fin) {
		if (fin.isBefore(debut))
			throw new IllegalStateException("La date de fin doit être après la date de début");
	}

	// Statistiques
	public long compter() {
		return stageRepos.count();
	}

	public List<Stage> trouverSansEncadrant() {
		return stageRepos.findByEnseignantIsNullOrderByIdDesc();
	}

	public List<Object[]> compterParEntreprise() {
		return stageRepos.compterParEntreprise();
	}

	public List<Object[]> compterParEnseignant() {
		return stageRepos.compterParEnseignant();
	}
}
