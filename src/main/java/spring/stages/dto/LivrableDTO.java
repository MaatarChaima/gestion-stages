package spring.stages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import spring.stages.model.Livrable;

// Livrable : titre et lien (GitHub, Drive...)
public class LivrableDTO {
	private Long id;
	private LocalDate dateDepot;
	@NotBlank(message = "Le titre est obligatoire")
	@Size(max = 100)
	private String titre;
	@NotBlank(message = "Le lien est obligatoire")
	@Size(max = 255)
	@Pattern(regexp = "https?://.+", message = "Le lien doit commencer par http:// ou https://")
	private String lien;

	public LivrableDTO() {
		super();
	}

	// Construire le DTO à partir de l'entité
	public LivrableDTO(Livrable l) {
		super();
		this.id = l.getId();
		this.dateDepot = l.getDateDepot();
		this.titre = l.getTitre();
		this.lien = l.getLien();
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
}
