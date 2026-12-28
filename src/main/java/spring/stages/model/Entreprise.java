package spring.stages.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
public class Entreprise {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@NotBlank(message = "Le nom est obligatoire")
	@Size(max = 100)
	private String nom;
	@NotBlank(message = "L'adresse est obligatoire")
	@Size(max = 100)
	private String adresse;
	@NotBlank(message = "L'email est obligatoire")
	@Email(message = "Email non valide")
	private String email;
	@NotBlank(message = "Le téléphone est obligatoire")
	@Size(max = 20)
	private String telephone;

	public Entreprise() {
		super();
	}

	public Entreprise(String nom, String adresse, String email, String telephone) {
		super();
		this.nom = nom;
		this.adresse = adresse;
		this.email = email;
		this.telephone = telephone;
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

	public String getAdresse() {
		return adresse;
	}

	public void setAdresse(String adresse) {
		this.adresse = adresse;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getTelephone() {
		return telephone;
	}

	public void setTelephone(String telephone) {
		this.telephone = telephone;
	}
}
