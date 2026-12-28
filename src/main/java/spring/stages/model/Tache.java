package spring.stages.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Tâche d'une étape
@Entity
public class Tache {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@NotBlank(message = "Le titre est obligatoire")
	@Size(max = 100)
	private String titre;
	@Enumerated(EnumType.STRING) // enregistrer le nom du statut dans la BD
	@Column(length = 20)
	private Statut statut = Statut.A_FAIRE;
	// correction demandée par l'enseignant
	@Size(max = 500)
	@Column(length = 500)
	private String commentaire;
	@ManyToOne
	private Etape etape;
	// ajouté, modifié ou évalué par l'enseignant et pas encore vu par l'étudiant
	private boolean nouveau;

	public Tache() {
		super();
	}

	public Tache(String titre, Etape etape) {
		super();
		this.titre = titre;
		this.etape = etape;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitre() {
		return titre;
	}

	public void setTitre(String titre) {
		this.titre = titre;
	}

	public Statut getStatut() {
		return statut;
	}

	public void setStatut(Statut statut) {
		this.statut = statut;
	}

	public String getCommentaire() {
		return commentaire;
	}

	public void setCommentaire(String commentaire) {
		this.commentaire = commentaire;
	}

	public Etape getEtape() {
		return etape;
	}

	public void setEtape(Etape etape) {
		this.etape = etape;
	}

	public boolean isNouveau() {
		return nouveau;
	}

	public void setNouveau(boolean nouveau) {
		this.nouveau = nouveau;
	}
}
