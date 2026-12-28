package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Enseignant;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {
	// Tous les enseignants, les plus récents en premier
	List<Enseignant> findAllByOrderByIdDesc();

	// Enseignant à partir de son login
	Enseignant findByUserUsername(String username);
}
