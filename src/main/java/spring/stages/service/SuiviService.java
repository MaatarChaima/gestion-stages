package spring.stages.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import spring.stages.model.Observation;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;
import spring.stages.repository.ObservationRepository;
import spring.stages.repository.ReunionRepository;

// Réunions et observations de l'enseignant
// getStageEnseignant vérifie à chaque fois que l'enseignant encadre bien le stage
@Service
public class SuiviService {
	@Autowired
	private StageService stageService;
	@Autowired
	private ReunionRepository reunionRepos;
	@Autowired
	private ObservationRepository observationRepos;

	// Réunions et bilans d'un stage, les plus récents en premier
	public List<Reunion> getReunions(Stage stage) {
		return reunionRepos.findByStageOrderByDateReunionDescHeureDesc(stage);
	}

	public List<Observation> getObservations(Stage stage) {
		return observationRepos.findByStageOrderByDateObservationDescIdDesc(stage);
	}

	public Reunion getReunion(Long id, String username) {
		Reunion reunion = reunionRepos.findById(id).get();
		stageService.getStageEnseignant(reunion.getStage().getId(), username);
		return reunion;
	}

	// Ajouter ou modifier une réunion
	public void saveReunion(Reunion reunion, Long idStage, String username) {
		if (reunion.getId() != null)
			getReunion(reunion.getId(), username);
		reunion.setStage(stageService.getStageEnseignant(idStage, username));
		reunion.setNouveau(true);
		reunionRepos.save(reunion);
	}

	// Supprimer une réunion et retourner l'id du stage
	public Long deleteReunion(Long id, String username) {
		Reunion reunion = getReunion(id, username);
		reunionRepos.delete(reunion);
		return reunion.getStage().getId();
	}

	public void ajouterObservation(String contenu, String recommandation, Long idStage, String username) {
		Stage stage = stageService.getStageEnseignant(idStage, username);
		Observation observation = new Observation(LocalDate.now(), contenu, recommandation, stage);
		observation.setNouveau(true);
		observationRepos.save(observation);
	}
}
