package spring.stages.model;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
public class Reunion {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@NotNull(message = "La date est obligatoire")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate dateReunion;
	@NotNull(message = "L'heure est obligatoire")
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime heure;
	@NotBlank(message = "L'objet est obligatoire")
	@Size(max = 100)
	private String objet;
	@NotBlank(message = "Le lieu est obligatoire")
	@Size(max = 100)
	private String lieu;
	@ManyToOne
	private Stage stage;
	// ajouté, modifié ou évalué par l'enseignant et pas encore vu par l'étudiant
	private boolean nouveau;

	public Reunion() {
		super();
	}

	public Reunion(LocalDate dateReunion, LocalTime heure, String objet, String lieu, Stage stage) {
		super();
		this.dateReunion = dateReunion;
		this.heure = heure;
		this.objet = objet;
		this.lieu = lieu;
		this.stage = stage;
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
