package spring.stages.model;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
public class Livrable {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private LocalDate dateDepot;
	@NotBlank(message = "Le titre est obligatoire")
	@Size(max = 100)
	private String titre;
	@NotBlank(message = "Le lien est obligatoire")
	@Size(max = 255)
	@Pattern(regexp = "https?://.+", message = "Le lien doit commencer par http:// ou https://")
	private String lien;
	@ManyToOne
	private Stage stage;

	public Livrable() {
		super();
	}

	public Livrable(LocalDate dateDepot, String titre, String lien, Stage stage) {
		super();
		this.dateDepot = dateDepot;
		this.titre = titre;
		this.lien = lien;
		this.stage = stage;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public LocalDate getDateDepot() {
		return dateDepot;
	}

	public void setDateDepot(LocalDate dateDepot) {
		this.dateDepot = dateDepot;
	}

	public String getTitre() {
		return titre;
	}

	public void setTitre(String titre) {
		this.titre = titre;
	}

	public String getLien() {
		return lien;
	}

	public void setLien(String lien) {
		this.lien = lien;
	}

	public Stage getStage() {
		return stage;
	}

	public void setStage(Stage stage) {
		this.stage = stage;
	}
}
