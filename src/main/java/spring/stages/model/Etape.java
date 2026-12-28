package spring.stages.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Phase du stage, découpée en tâches
@Entity
public class Etape {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@NotBlank(message = "Le titre est obligatoire")
	@Size(max = 100)
	private String titre;
	@ManyToOne
	private Stage stage;
	@OneToMany(mappedBy = "etape", cascade = CascadeType.REMOVE)
	private List<Tache> taches = new ArrayList<Tache>();
	// ajouté, modifié ou évalué par l'enseignant et pas encore vu par l'étudiant
	private boolean nouveau;

	public Etape() {
		super();
	}

	public Etape(String titre, Stage stage) {
		super();
		this.titre = titre;
		this.stage = stage;
	}

	// Nombre de tâches validées
	public int getNbreValidees() {
		int nbre = 0;
		for (Tache t : taches) {
			if (t.getStatut() == Statut.VALIDE)
				nbre++;
		}
		return nbre;
	}

	// Une étape est validée quand toutes ses tâches sont validées
	public boolean isValidee() {
		return !taches.isEmpty() && getNbreValidees() == taches.size();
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

	public Stage getStage() {
		return stage;
	}

	public void setStage(Stage stage) {
		this.stage = stage;
	}

	public List<Tache> getTaches() {
		return taches;
	}

	public void setTaches(List<Tache> taches) {
		this.taches = taches;
	}

	public boolean isNouveau() {
		return nouveau;
	}

	public void setNouveau(boolean nouveau) {
		this.nouveau = nouveau;
	}
}
