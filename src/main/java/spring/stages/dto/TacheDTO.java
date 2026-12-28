package spring.stages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import spring.stages.model.Statut;
import spring.stages.model.Tache;

// Tâche envoyée ou reçue en JSON
public class TacheDTO {
	private Long id;
	@NotBlank(message = "Le titre est obligatoire")
	@Size(max = 100)
	private String titre;
	private Statut statut;
	private String commentaire;
	private boolean nouveau;

	public TacheDTO() {
		super();
	}

	// Construire le DTO à partir de l'entité
	public TacheDTO(Tache t) {
		super();
		this.id = t.getId();
		this.titre = t.getTitre();
		this.statut = t.getStatut();
		this.commentaire = t.getCommentaire();
		this.nouveau = t.isNouveau();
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

	public boolean isNouveau() {
		return nouveau;
	}

	public void setNouveau(boolean nouveau) {
		this.nouveau = nouveau;
	}
}
