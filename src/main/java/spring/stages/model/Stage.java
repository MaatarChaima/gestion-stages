package spring.stages.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
public class Stage {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@NotBlank(message = "Le sujet est obligatoire")
	@Size(max = 200)
	private String sujet;
	@NotNull(message = "La date de début est obligatoire")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate dateDebut;
	@NotNull(message = "La date de fin est obligatoire")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate dateFin;
	@NotNull(message = "L'étudiant est obligatoire")
	@OneToOne // un étudiant a un seul stage
	private Etudiant etudiant;
	@NotNull(message = "L'entreprise est obligatoire")
	@ManyToOne
	private Entreprise entreprise;
	@ManyToOne // encadrant, affecté plus tard par l'administrateur
	private Enseignant enseignant;
	@OneToMany(mappedBy = "stage", cascade = CascadeType.REMOVE)
	private List<Etape> etapes = new ArrayList<Etape>();
	@OneToMany(mappedBy = "stage", cascade = CascadeType.REMOVE)
	private List<Reunion> reunions = new ArrayList<Reunion>();
	@OneToMany(mappedBy = "stage", cascade = CascadeType.REMOVE)
	private List<Observation> observations = new ArrayList<Observation>();
	@OneToMany(mappedBy = "stage", cascade = CascadeType.REMOVE)
	private List<Livrable> livrables = new ArrayList<Livrable>();

	public Stage() {
		super();
	}

	public Stage(String sujet, LocalDate dateDebut, LocalDate dateFin, Etudiant etudiant, Entreprise entreprise, Enseignant enseignant) {
		super();
		this.sujet = sujet;
		this.dateDebut = dateDebut;
		this.dateFin = dateFin;
		this.etudiant = etudiant;
		this.entreprise = entreprise;
		this.enseignant = enseignant;
	}

	// Progression = pourcentage des tâches validées
	public int getProgression() {
		int total = 0;
		int validees = 0;
		for (Etape e : etapes) {
			total += e.getTaches().size();
			validees += e.getNbreValidees();
		}
		return total == 0 ? 0 : validees * 100 / total;
	}

	// Nombre de tâches que l'enseignant doit évaluer
	public int getNbreEnRevue() {
		int nbre = 0;
		for (Etape e : etapes) {
			for (Tache t : e.getTaches()) {
				if (t.getStatut() == Statut.EN_REVUE)
					nbre++;
			}
		}
		return nbre;
	}

	// Pourcentage de la durée du stage déjà écoulée
	public long getTempsEcoule() {
		long duree = Math.max(1, ChronoUnit.DAYS.between(dateDebut, dateFin));
		long ecoule = ChronoUnit.DAYS.between(dateDebut, LocalDate.now());
		return Math.min(100, Math.max(0, ecoule * 100 / duree));
	}

	// En retard : plus de 20 points entre le temps écoulé et la progression
	public String getSituation() {
		if (LocalDate.now().isBefore(dateDebut))
			return "A_VENIR";
		if (getProgression() == 100)
			return "TERMINE";
		return getTempsEcoule() - getProgression() > 20 ? "EN_RETARD" : "DANS_LES_TEMPS";
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getSujet() {
		return sujet;
	}

	public void setSujet(String sujet) {
		this.sujet = sujet;
	}

	public LocalDate getDateDebut() {
		return dateDebut;
	}

	public void setDateDebut(LocalDate dateDebut) {
		this.dateDebut = dateDebut;
	}

	public LocalDate getDateFin() {
		return dateFin;
	}

	public void setDateFin(LocalDate dateFin) {
		this.dateFin = dateFin;
	}

	public Etudiant getEtudiant() {
		return etudiant;
	}

	public void setEtudiant(Etudiant etudiant) {
		this.etudiant = etudiant;
	}

	public Entreprise getEntreprise() {
		return entreprise;
	}

	public void setEntreprise(Entreprise entreprise) {
		this.entreprise = entreprise;
	}

	public Enseignant getEnseignant() {
		return enseignant;
	}

	public void setEnseignant(Enseignant enseignant) {
		this.enseignant = enseignant;
	}

	public List<Etape> getEtapes() {
		return etapes;
	}

	public void setEtapes(List<Etape> etapes) {
		this.etapes = etapes;
	}

	public List<Reunion> getReunions() {
		return reunions;
	}

	public void setReunions(List<Reunion> reunions) {
		this.reunions = reunions;
	}

	public List<Observation> getObservations() {
		return observations;
	}

	public void setObservations(List<Observation> observations) {
		this.observations = observations;
	}

	public List<Livrable> getLivrables() {
		return livrables;
	}

	public void setLivrables(List<Livrable> livrables) {
		this.livrables = livrables;
	}
}
