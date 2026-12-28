package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Entreprise;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {
	// Toutes les entreprises, les plus récentes en premier
	List<Entreprise> findAllByOrderByIdDesc();
}
