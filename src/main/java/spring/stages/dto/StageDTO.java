package spring.stages.dto;

import java.time.LocalDate;

import spring.stages.model.Stage;

// Informations du stage (sans le compte ni le mot de passe)
public class StageDTO {
	private Long id;
	private String sujet;
	private LocalDate dateDebut;
	private LocalDate dateFin;
	private String etudiant;
	private String classe;
	private String filiere;
	private String specialite;
	private Long idEntreprise;
	private String entreprise;
	private String encadrant;
	private int progression;

	public StageDTO() {
		super();
	}

	// Construire le DTO à partir de l'entité
	public StageDTO(Stage s) {
		super();
		this.id = s.getId();
		this.sujet = s.getSujet();
		this.dateDebut = s.getDateDebut();
		this.dateFin = s.getDateFin();
		this.etudiant = s.getEtudiant().getNomComplet();
		this.classe = s.getEtudiant().getClasse();
		this.filiere = s.getEtudiant().getFiliere();
		this.specialite = s.getEtudiant().getSpecialite();
		this.idEntreprise = s.getEntreprise().getId();
		this.entreprise = s.getEntreprise().getNom();
		// le stage peut ne pas avoir encore d'encadrant
		if (s.getEnseignant() != null)
			this.encadrant = s.getEnseignant().getNomComplet();
		this.progression = s.getProgression();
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

	public String getEtudiant() {
		return etudiant;
	}

	public void setEtudiant(String etudiant) {
		this.etudiant = etudiant;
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

	public Long getIdEntreprise() {
		return idEntreprise;
	}

	public void setIdEntreprise(Long idEntreprise) {
		this.idEntreprise = idEntreprise;
	}

	public String getEntreprise() {
		return entreprise;
	}

	public void setEntreprise(String entreprise) {
		this.entreprise = entreprise;
	}

	public String getEncadrant() {
		return encadrant;
	}

	public void setEncadrant(String encadrant) {
		this.encadrant = encadrant;
	}

	public int getProgression() {
		return progression;
	}

	public void setProgression(int progression) {
		this.progression = progression;
	}
}
