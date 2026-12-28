package spring.stages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Informations du stage que l'étudiant peut modifier
public class ModifStageDTO {
	@NotBlank(message = "Le sujet est obligatoire")
	@Size(max = 200)
	private String sujet;
	@NotNull(message = "L'entreprise est obligatoire")
	private Long idEntreprise;
	@NotNull(message = "La date de début est obligatoire")
	private LocalDate dateDebut;
	@NotNull(message = "La date de fin est obligatoire")
	private LocalDate dateFin;

	public ModifStageDTO() {
		super();
	}

	public String getSujet() {
		return sujet;
	}

	public void setSujet(String sujet) {
		this.sujet = sujet;
	}

	public Long getIdEntreprise() {
		return idEntreprise;
	}

	public void setIdEntreprise(Long idEntreprise) {
		this.idEntreprise = idEntreprise;
	}

	public LocalDate getDateDebut() {
		return dateDebut;
	}

	public void setDateDebut(LocalDate dateDebut) {
		this.dateDebut = dateDebut;
	}

	public LocalDate getDateFin() {
		return dateFin;
	}

	public void setDateFin(LocalDate dateFin) {
		this.dateFin = dateFin;
	}
}
