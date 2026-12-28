package spring.stages.model;

import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
public class Etudiant extends Personne {
	@NotBlank(message = "La classe est obligatoire")
	@Size(max = 20)
	private String classe;
	@NotBlank(message = "La filière est obligatoire")
	@Size(max = 100)
	private String filiere;
	@NotBlank(message = "La spécialité est obligatoire")
	@Size(max = 100)
	private String specialite;

	public Etudiant() {
		super();
	}

	public Etudiant(String nom, String prenom, String email, User user, String classe, String filiere,
			String specialite) {
		super(nom, prenom, email, user);
		this.classe = classe;
		this.filiere = filiere;
		this.specialite = specialite;
	}

	public String getClasse() {
		return classe;
	}

	public void setClasse(String classe) {
		this.classe = classe;
	}

	public String getFiliere() {
		return filiere;
	}

	public void setFiliere(String filiere) {
		this.filiere = filiere;
	}

	public String getSpecialite() {
		return specialite;
	}

	public void setSpecialite(String specialite) {
		this.specialite = specialite;
	}
}
