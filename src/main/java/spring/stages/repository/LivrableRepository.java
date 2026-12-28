package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Livrable;
import spring.stages.model.Stage;

public interface LivrableRepository extends JpaRepository<Livrable, Long> {
	// Livrables d'un stage, les plus récents en premier
	List<Livrable> findByStageOrderByDateDepotDescIdDesc(Stage stage);
}
