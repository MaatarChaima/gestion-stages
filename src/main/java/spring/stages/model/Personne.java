package spring.stages.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Classe mère : attributs communs à Etudiant et Enseignant (pas de table "personne")
@MappedSuperclass
public abstract class Personne {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@NotBlank(message = "Le nom est obligatoire")
	@Size(max = 50)
	private String nom;
	@NotBlank(message = "Le prénom est obligatoire")
	@Size(max = 50)
	private String prenom;
	@NotBlank(message = "L'email est obligatoire")
	@Email(message = "Email non valide")
	private String email;
	// compte de connexion, enregistré et supprimé avec la personne
	@OneToOne(cascade = CascadeType.ALL)
	private User user;

	public Personne() {
		super();
	}

	public Personne(String nom, String prenom, String email, User user) {
		super();
		this.nom = nom;
		this.prenom = prenom;
		this.email = email;
		this.user = user;
	}

	public String getNomComplet() {
		return prenom + " " + nom;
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

	public String getPrenom() {
		return prenom;
	}

	public void setPrenom(String prenom) {
		this.prenom = prenom;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}
}
