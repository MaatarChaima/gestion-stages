package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Observation;
import spring.stages.model.Stage;

public interface ObservationRepository extends JpaRepository<Observation, Long> {
	// Bilans d'un stage, les plus récents en premier
	List<Observation> findByStageOrderByDateObservationDescIdDesc(Stage stage);
}
