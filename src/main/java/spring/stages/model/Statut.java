package spring.stages.model;

// Avancement d'une tâche (colonnes du tableau, dans l'ordre)
public enum Statut {
	A_FAIRE("À faire"),
	EN_COURS("En cours"),
	EN_REVUE("En revue"),
	CORRECTION("Correction"),
	VALIDE("Validé");

	private final String libelle;

	Statut(String libelle) {
		this.libelle = libelle;
	}

	public String getLibelle() {
		return libelle;
	}
}
