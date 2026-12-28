package spring.stages.model;

import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
public class Enseignant extends Personne {
	@NotBlank(message = "La spécialité est obligatoire")
	@Size(max = 50)
	private String specialite;

	public Enseignant() {
		super();
	}

	public Enseignant(String nom, String prenom, String email, User user, String specialite) {
		super(nom, prenom, email, user);
		this.specialite = specialite;
	}

	public String getSpecialite() {
		return specialite;
	}

	public void setSpecialite(String specialite) {
		this.specialite = specialite;
	}
}
