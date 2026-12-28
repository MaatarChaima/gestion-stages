package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import spring.stages.model.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
	// Recherche par nom, prénom ou email, avec un filtre sur la classe (ignoré s'il est vide)
	@Query("select e from Etudiant e where (concat(e.prenom, ' ', e.nom) like :mc or e.email like :mc) "
			+ "and (:classe = '' or e.classe = :classe)")
	Page<Etudiant> rechercher(@Param("mc") String mc, @Param("classe") String classe, Pageable pageable);

	// Classes existantes, pour la liste déroulante du filtre
	@Query("select distinct e.classe from Etudiant e order by e.classe")
	List<String> listerClasses();

	// Etudiants qui n'ont pas encore de stage
	@Query("select e from Etudiant e where e not in (select s.etudiant from Stage s) order by e.id desc")
	List<Etudiant> trouverSansStage();

	// Tous les étudiants par ordre alphabétique (liste déroulante du formulaire de stage)
	List<Etudiant> findAllByOrderByNomAsc();

	// Etudiant à partir de son login
	Etudiant findByUserUsername(String username);
}
