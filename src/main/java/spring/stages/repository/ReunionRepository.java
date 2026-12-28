package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Reunion;
import spring.stages.model.Stage;

public interface ReunionRepository extends JpaRepository<Reunion, Long> {
	// Réunions d'un stage, les plus récentes en premier
	List<Reunion> findByStageOrderByDateReunionDescHeureDesc(Stage stage);
}
