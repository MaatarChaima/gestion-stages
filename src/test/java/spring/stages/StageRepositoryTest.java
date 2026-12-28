package spring.stages;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import spring.stages.model.Entreprise;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.model.User;
import spring.stages.repository.EntrepriseRepository;
import spring.stages.repository.EtudiantRepository;
import spring.stages.repository.StageRepository;
import spring.stages.repository.UserRepository;

// Tests de persistance
@DataJpaTest
class StageRepositoryTest {
	@Autowired
	private StageRepository stageRepos;
	@Autowired
	private EtudiantRepository etudiantRepos;
	@Autowired
	private EntrepriseRepository entrepriseRepos;
	@Autowired
	private UserRepository userRepos;

	private Etudiant ali;
	private Entreprise entreprise;

	@BeforeEach
	void preparer() {
		User user = new User("ali", "ali", true, List.of());
		ali = etudiantRepos.save(new Etudiant("Ben Salah", "Ali", "ali@exemple.tn", user, "3GLID4", "Génie informatique",
				"Génie logiciel et informatique décisionnelle"));
		entreprise = entrepriseRepos.save(new Entreprise("Data Sud", "Gabès", "data@exemple.tn", "75000002"));
		stageRepos.saveAndFlush(nouveauStage());
	}

	private Stage nouveauStage() {
		return new Stage("Gestion de stock", LocalDate.of(2027, 2, 1), LocalDate.of(2027, 5, 31), ali, entreprise, null);
	}

	@Test
	void leCompteEstEnregistreAvecLEtudiant() {
		assertTrue(userRepos.existsById("ali"));
	}

	@Test
	void trouverLeStageParLogin() {
		assertEquals("Gestion de stock", stageRepos.findByEtudiantUserUsername("ali").get().getSujet());
	}

	@Test
	void trouverLesStagesSansEncadrant() {
		assertEquals(1, stageRepos.findByEnseignantIsNullOrderByIdDesc().size());
	}

	@Test
	void unEtudiantNePeutPasAvoirDeuxStages() {
		assertThrows(DataIntegrityViolationException.class, () -> stageRepos.saveAndFlush(nouveauStage()));
	}
}
