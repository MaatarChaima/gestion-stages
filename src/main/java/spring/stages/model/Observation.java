package spring.stages.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
public class Observation {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private LocalDate dateObservation;
	@NotBlank(message = "L'observation est obligatoire")
	@Size(max = 1000)
	@Column(length = 1000)
	private String contenu;
	@Size(max = 1000)
	@Column(length = 1000)
	private String recommandation;
	@ManyToOne
	private Stage stage;
	// ajouté, modifié ou évalué par l'enseignant et pas encore vu par l'étudiant
	private boolean nouveau;

	public Observation() {
		super();
	}

	public Observation(LocalDate dateObservation, String contenu, String recommandation, Stage stage) {
		super();
		this.dateObservation = dateObservation;
		this.contenu = contenu;
		this.recommandation = recommandation;
		this.stage = stage;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public LocalDate getDateObservation() {
		return dateObservation;
	}

	public void setDateObservation(LocalDate dateObservation) {
		this.dateObservation = dateObservation;
	}

	public String getContenu() {
		return contenu;
	}

	public void setContenu(String contenu) {
		this.contenu = contenu;
	}

	public String getRecommandation() {
		return recommandation;
	}

	public void setRecommandation(String recommandation) {
		this.recommandation = recommandation;
	}

	public Stage getStage() {
		return stage;
	}

	public void setStage(Stage stage) {
		this.stage = stage;
	}

	public boolean isNouveau() {
		return nouveau;
	}

	public void setNouveau(boolean nouveau) {
		this.nouveau = nouveau;
	}
}
