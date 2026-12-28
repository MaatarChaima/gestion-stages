package spring.stages.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import spring.stages.model.Entreprise;
import spring.stages.repository.EntrepriseRepository;

@Service
public class EntrepriseService {
	@Autowired
	private EntrepriseRepository entrepriseRepos;

	public List<Entreprise> findAll() {
		return entrepriseRepos.findAllByOrderByIdDesc(); // les plus récents en premier
	}

	public Entreprise findById(Long id) {
		return entrepriseRepos.findById(id).get();
	}

	public void save(Entreprise entreprise) {
		entrepriseRepos.save(entreprise);
	}

	public void delete(Long id) {
		entrepriseRepos.deleteById(id);
	}
}
