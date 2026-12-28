package spring.stages.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import spring.stages.model.Etudiant;
import spring.stages.repository.EtudiantRepository;

@Service
public class EtudiantService {
	@Autowired
	private EtudiantRepository etudiantRepos;
	@Autowired
	private CompteService compteService;

	public Page<Etudiant> chercher(String motCle, String classe, int page, String tri, String sens) {
		Sort ordre = Sort.by(Sort.Direction.fromString(sens), tri);
		return etudiantRepos.rechercher("%" + motCle + "%", classe, PageRequest.of(page, 6, ordre));
	}

	public List<String> listerClasses() {
		return etudiantRepos.listerClasses();
	}

	public List<Etudiant> trouverSansStage() {
		return etudiantRepos.trouverSansStage();
	}

	public List<Etudiant> findAll() {
		return etudiantRepos.findAllByOrderByNomAsc();
	}

	public Etudiant findByUsername(String username) {
		return etudiantRepos.findByUserUsername(username);
	}

	public Etudiant findById(Long id) {
		return etudiantRepos.findById(id).get();
	}

	// Ajouter un étudiant avec son compte de connexion
	public void ajouter(Etudiant etudiant, String username, String password) {
		etudiant.setUser(compteService.creerCompte(username, password, "ETUDIANT"));
		etudiantRepos.save(etudiant);
	}

	// Modifier un étudiant en gardant son compte
	public void modifier(Etudiant etudiant) {
		etudiant.setUser(findById(etudiant.getId()).getUser());
		etudiantRepos.save(etudiant);
	}

	// L'étudiant connecté modifie son email
	public Etudiant modifierEmail(String email, String username) {
		Etudiant etudiant = findByUsername(username);
		etudiant.setEmail(email);
		return etudiantRepos.save(etudiant);
	}

	public void delete(Long id) {
		etudiantRepos.deleteById(id);
	}
}
