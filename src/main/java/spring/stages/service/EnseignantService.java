package spring.stages.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import spring.stages.model.Enseignant;
import spring.stages.repository.EnseignantRepository;

@Service
public class EnseignantService {
	@Autowired
	private EnseignantRepository enseignantRepos;
	@Autowired
	private CompteService compteService;

	public List<Enseignant> findAll() {
		return enseignantRepos.findAllByOrderByIdDesc(); // les plus récents en premier
	}

	public Enseignant findByUsername(String username) {
		return enseignantRepos.findByUserUsername(username);
	}

	public Enseignant findById(Long id) {
		return enseignantRepos.findById(id).get();
	}

	// Ajouter un enseignant avec son compte de connexion
	public void ajouter(Enseignant enseignant, String username, String password) {
		enseignant.setUser(compteService.creerCompte(username, password, "ENSEIGNANT"));
		enseignantRepos.save(enseignant);
	}

	// Modifier un enseignant en gardant son compte
	public void modifier(Enseignant enseignant) {
		enseignant.setUser(findById(enseignant.getId()).getUser());
		enseignantRepos.save(enseignant);
	}

	public void delete(Long id) {
		enseignantRepos.deleteById(id);
	}
}
