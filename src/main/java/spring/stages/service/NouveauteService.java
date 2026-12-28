package spring.stages.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import spring.stages.model.Etape;
import spring.stages.model.Observation;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;
import spring.stages.model.Tache;
import spring.stages.repository.EtapeRepository;
import spring.stages.repository.ObservationRepository;
import spring.stages.repository.ReunionRepository;
import spring.stages.repository.TacheRepository;

// Nouveautés de l'enseignant que l'étudiant n'a pas encore vues
@Service
public class NouveauteService {
	@Autowired
	private EtapeRepository etapeRepos;
	@Autowired
	private TacheRepository tacheRepos;
	@Autowired
	private ReunionRepository reunionRepos;
	@Autowired
	private ObservationRepository observationRepos;

	// Nombre de nouveautés par page de l'espace étudiant
	public Map<String, Integer> compter(Stage stage) {
		int taches = 0;
		int suivi = 0;
		for (Etape e : stage.getEtapes()) {
			if (e.isNouveau())
				taches++;
			for (Tache t : e.getTaches()) {
				if (t.isNouveau())
					taches++;
			}
		}
		for (Reunion r : stage.getReunions()) {
			if (r.isNouveau())
				suivi++;
		}
		for (Observation o : stage.getObservations()) {
			if (o.isNouveau())
				suivi++;
		}
		Map<String, Integer> m = new HashMap<String, Integer>();
		m.put("taches", taches);
		m.put("stage", suivi);
		return m;
	}

	// L'étudiant a consulté la page "Plan de travail"
	public void marquerTachesVues(Stage stage) {
		for (Etape e : stage.getEtapes()) {
			e.setNouveau(false);
			etapeRepos.save(e);
			for (Tache t : e.getTaches()) {
				t.setNouveau(false);
				tacheRepos.save(t);
			}
		}
	}

	// L'étudiant a consulté la page "Mon stage"
	public void marquerStageVu(Stage stage) {
		for (Reunion r : stage.getReunions()) {
			r.setNouveau(false);
			reunionRepos.save(r);
		}
		for (Observation o : stage.getObservations()) {
			o.setNouveau(false);
			observationRepos.save(o);
		}
	}
}
