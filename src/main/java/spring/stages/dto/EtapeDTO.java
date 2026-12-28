package spring.stages.dto;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import spring.stages.model.Etape;
import spring.stages.model.Tache;

// Phase avec ses tâches
public class EtapeDTO {
	private Long id;
	@NotBlank(message = "Le titre est obligatoire")
	@Size(max = 100)
	private String titre;
	private boolean validee;
	private int nbreValidees;
	private boolean nouveau;
	private List<TacheDTO> taches = new ArrayList<TacheDTO>();

	public EtapeDTO() {
		super();
	}

	// Construire le DTO à partir de l'entité
	public EtapeDTO(Etape e) {
		super();
		this.id = e.getId();
		this.titre = e.getTitre();
		this.validee = e.isValidee();
		this.nbreValidees = e.getNbreValidees();
		this.nouveau = e.isNouveau();
		for (Tache t : e.getTaches())
			this.taches.add(new TacheDTO(t));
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

	public boolean isValidee() {
		return validee;
	}

	public void setValidee(boolean validee) {
		this.validee = validee;
	}

	public int getNbreValidees() {
		return nbreValidees;
	}

	public void setNbreValidees(int nbreValidees) {
		this.nbreValidees = nbreValidees;
	}

	public boolean isNouveau() {
		return nouveau;
	}

	public void setNouveau(boolean nouveau) {
		this.nouveau = nouveau;
	}

	public List<TacheDTO> getTaches() {
		return taches;
	}

	public void setTaches(List<TacheDTO> taches) {
		this.taches = taches;
	}
}
