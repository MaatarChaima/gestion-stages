package spring.stages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import spring.stages.model.Etudiant;

// Nom et email de l'étudiant connecté (seul l'email est modifiable)
public class ProfilDTO {
	private String nom;
	@NotBlank(message = "L'email est obligatoire")
	@Email(message = "Email non valide")
	private String email;

	public ProfilDTO() {
		super();
	}

	// Construire le DTO à partir de l'entité
	public ProfilDTO(Etudiant e) {
		super();
		this.nom = e.getNomComplet();
		this.email = e.getEmail();
	}

	public String getNom() {
		return nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
}
