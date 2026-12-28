package spring.stages.dto;

import spring.stages.model.Entreprise;

// Entreprise à choisir dans la liste
public class EntrepriseDTO {
	private Long id;
	private String nom;

	public EntrepriseDTO() {
		super();
	}

	// Construire le DTO à partir de l'entité
	public EntrepriseDTO(Entreprise e) {
		super();
		this.id = e.getId();
		this.nom = e.getNom();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNom() {
		return nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}
}
