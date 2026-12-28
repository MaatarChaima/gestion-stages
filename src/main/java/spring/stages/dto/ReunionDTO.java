package spring.stages.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import spring.stages.model.Reunion;

// Réunion de suivi
public class ReunionDTO {
	private Long id;
	private LocalDate dateReunion;
	private LocalTime heure;
	private String objet;
	private String lieu;
	private boolean nouveau;

	public ReunionDTO() {
		super();
	}

	// Construire le DTO à partir de l'entité
	public ReunionDTO(Reunion r) {
		super();
		this.id = r.getId();
		this.dateReunion = r.getDateReunion();
		this.heure = r.getHeure();
		this.objet = r.getObjet();
		this.lieu = r.getLieu();
		this.nouveau = r.isNouveau();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public LocalDate getDateReunion() {
		return dateReunion;
	}

	public void setDateReunion(LocalDate dateReunion) {
		this.dateReunion = dateReunion;
	}

	public LocalTime getHeure() {
		return heure;
	}

	public void setHeure(LocalTime heure) {
		this.heure = heure;
	}

	public String getObjet() {
		return objet;
	}

	public void setObjet(String objet) {
		this.objet = objet;
	}

	public String getLieu() {
		return lieu;
	}

	public void setLieu(String lieu) {
		this.lieu = lieu;
	}

	public boolean isNouveau() {
		return nouveau;
	}

	public void setNouveau(boolean nouveau) {
		this.nouveau = nouveau;
	}
}
