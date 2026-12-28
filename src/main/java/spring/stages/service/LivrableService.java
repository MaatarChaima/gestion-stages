package spring.stages.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import spring.stages.model.Livrable;
import spring.stages.model.Stage;
import spring.stages.repository.LivrableRepository;

// Livrables déposés par l'étudiant : un titre et un lien
@Service
public class LivrableService {
	@Autowired
	private StageService stageService;
	@Autowired
	private LivrableRepository livrableRepos;

	// Livrables d'un stage, les plus récents en premier
	public List<Livrable> getLivrables(Stage stage) {
		return livrableRepos.findByStageOrderByDateDepotDescIdDesc(stage);
	}

	public Livrable ajouter(String titre, String lien, String username) {
		Stage stage = stageService.getStageEtudiant(username);
		return livrableRepos.save(new Livrable(LocalDate.now(), titre, lien, stage));
	}

	public Livrable modifier(Long id, String titre, String lien, String username) {
		Livrable livrable = getLivrable(id, username);
		livrable.setTitre(titre);
		livrable.setLien(lien);
		livrable.setDateDepot(LocalDate.now());
		return livrableRepos.save(livrable);
	}

	public void delete(Long id, String username) {
		livrableRepos.delete(getLivrable(id, username));
	}

	// Le livrable doit appartenir au stage de l'étudiant connecté
	private Livrable getLivrable(Long id, String username) {
		Livrable livrable = livrableRepos.findById(id).get();
		if (!livrable.getStage().getId().equals(stageService.getStageEtudiant(username).getId()))
			throw new AccessDeniedException("Ce livrable n'appartient pas à votre stage");
		return livrable;
	}
}
