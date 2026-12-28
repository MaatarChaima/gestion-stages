package spring.stages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import spring.stages.model.Stage;

public interface StageRepository extends JpaRepository<Stage, Long> {
	// Tous les stages, les plus récents en premier
	List<Stage> findAllByOrderByIdDesc();

	// Stage d'un étudiant (à partir de son login)
	Optional<Stage> findByEtudiantUserUsername(String username);

	// Stages encadrés par un enseignant (à partir de son login)
	List<Stage> findByEnseignantUserUsername(String username);

	// Stages sans encadrant
	List<Stage> findByEnseignantIsNullOrderByIdDesc();

	// Nombre de stagiaires par entreprise : [nom, nombre]
	@Query("select s.entreprise.nom, count(s) from Stage s group by s.entreprise.nom order by count(s) desc")
	List<Object[]> compterParEntreprise();

	// Nombre d'étudiants par enseignant, même ceux qui n'en ont aucun : [prénom, nom, nombre]
	@Query("select e.prenom, e.nom, count(s) from Enseignant e left join Stage s on s.enseignant = e "
			+ "group by e.id, e.prenom, e.nom order by count(s) desc")
	List<Object[]> compterParEnseignant();
}
