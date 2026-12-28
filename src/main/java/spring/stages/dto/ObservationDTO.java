package spring.stages.dto;

import java.time.LocalDate;

import spring.stages.model.Observation;

// Bilan de suivi écrit par l'enseignant
public class ObservationDTO {
	private Long id;
	private LocalDate dateObservation;
	private String contenu;
	private String recommandation;
	private boolean nouveau;

	public ObservationDTO() {
		super();
	}

	// Construire le DTO à partir de l'entité
	public ObservationDTO(Observation o) {
		super();
		this.id = o.getId();
		this.dateObservation = o.getDateObservation();
		this.contenu = o.getContenu();
		this.recommandation = o.getRecommandation();
		this.nouveau = o.isNouveau();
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

	public boolean isNouveau() {
		return nouveau;
	}

	public void setNouveau(boolean nouveau) {
		this.nouveau = nouveau;
	}
}
