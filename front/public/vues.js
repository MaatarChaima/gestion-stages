// Vues de l'espace étudiant : chaque fonction reçoit les données JSON de l'API et renvoie du HTML

// Afficher un texte en évitant l'injection de code HTML
const h = texte => String(texte ?? '').replace(/[&<>"']/g, c => `&#${c.charCodeAt(0)};`);
const icone = nom => `<svg class="icone" aria-hidden="true"><use href="/css/img/icones.svg#${nom}" /></svg>`;
const nouveau = element => element.nouveau ? ' <span class="nouveau">Nouveau</span>' : '';
// "2027-02-01" devient "01/02/2027"
const jour = date => date.split('-').reverse().join('/');
// Date dans une petite case : jour, puis mois et année
const caseJour = date => {
	const [annee, mois, j] = date.split('-');
	const noms = ['janv.', 'févr.', 'mars', 'avr.', 'mai', 'juin', 'juil.', 'août', 'sept.', 'oct.', 'nov.', 'déc.'];
	return `<time class="jour"><b>${j}</b><span>${noms[mois - 1]} ${annee}</span></time>`;
};
const alerte = message => `<div class="alerte">${icone('alerte')}${h(message)}</div>`;
// Boutons en bas d'une fenêtre
const boutons = `<div class="fin"><button type="button" class="bouton clair" data-fermer>Annuler</button><button class="bouton">Enregistrer</button></div>`;

// ---------- Mon stage ----------

function vueStage({ profil, stage, reunions, observations, entreprises }) {
	// étudiant sans stage : son email reste modifiable
	if (!stage) return `
		<header class="fiche"><div class="haut seul">
			<div><h2>${h(profil.nom)}</h2><p class="email">${icone('email')}${h(profil.email)}</p></div>
			<button class="bouton clair petit" title="Modifier mon email" data-ouvrir="fenetreEmail" data-email="${h(profil.email)}">${icone('editer')}Modifier</button>
		</div></header>
		<dialog id="fenetreEmail"><form data-envoi="email">
			<h2></h2>
			<div class="champ"><label for="email">Email</label><input type="email" id="email" name="email" maxlength="255" required></div>
			${boutons}
		</form></dialog>`;

	return `
		<header class="fiche">
			<div class="haut">
				<div class="anneau" style="--p: ${stage.progression}%">${stage.progression} %</div>
				<div><h2>${h(stage.sujet)}</h2><p class="email">${icone('email')}${h(profil.email)}</p></div>
				<button class="bouton clair petit" title="Modifier mes informations" data-ouvrir="fenetreStage" data-email="${h(profil.email)}" data-sujet="${h(stage.sujet)}" data-id-entreprise="${stage.idEntreprise}" data-date-debut="${stage.dateDebut}" data-date-fin="${stage.dateFin}">${icone('editer')}Modifier</button>
			</div>
			<dl>
				<div><dt>${icone('classe')}Classe</dt><dd>${h(stage.classe)}</dd></div>
				<div><dt>${icone('etudiants')}${h(stage.filiere)}</dt><dd>${h(stage.specialite)}</dd></div>
				<div><dt>${icone('entreprises')}Entreprise</dt><dd>${h(stage.entreprise)}</dd></div>
				<div><dt>${icone('encadrant')}Encadrant</dt><dd>${h(stage.encadrant ?? 'Pas encore affecté')}</dd></div>
				<div><dt>${icone('calendrier')}Période</dt><dd><span>${jour(stage.dateDebut)}</span> au <span>${jour(stage.dateFin)}</span></dd></div>
			</dl>
		</header>
		<div class="colonnes">
			<section class="bloc carte">
				<header><h2>Réunions de suivi</h2></header>
				<ul class="liste" data-page="4">${reunions.map(r => `
					<li>${caseJour(r.dateReunion)}
						<div>
							<b>${h(r.objet)}</b>${nouveau(r)}
							<span class="info">${icone('heure')}${r.heure.slice(0, 5)}</span>
							<span class="info">${icone('lieu')}${h(r.lieu)}</span>
						</div>
					</li>`).join('')}</ul>
				${reunions.length ? '' : '<p class="vide">Aucune réunion prévue.</p>'}
			</section>
			<section class="bloc carte">
				<header><h2>Bilans de suivi</h2></header>
				<ul class="liste" data-page="4">${observations.map(o => `
					<li>${caseJour(o.dateObservation)}
						<div>
							${h(o.contenu)}${nouveau(o)}
							${o.recommandation ? `<p class="conseil"><small>Recommandation</small>${h(o.recommandation)}</p>` : ''}
						</div>
					</li>`).join('')}</ul>
				${observations.length ? '' : '<p class="vide">Aucun bilan pour le moment.</p>'}
			</section>
		</div>
		<dialog id="fenetreStage"><form data-envoi="stage">
			<h2></h2>
			<div class="champ"><label for="sujet">Sujet du stage</label><input type="text" id="sujet" name="sujet" maxlength="200" required></div>
			<div class="champ"><label for="idEntreprise">Entreprise</label>
				<select id="idEntreprise" name="idEntreprise" required>${entreprises.map(e => `<option value="${e.id}">${h(e.nom)}</option>`).join('')}</select>
			</div>
			<div class="duo">
				<div class="champ"><label for="dateDebut">Date de début</label><input type="date" id="dateDebut" name="dateDebut" required></div>
				<div class="champ"><label for="dateFin">Date de fin</label><input type="date" id="dateFin" name="dateFin" required></div>
			</div>
			<div class="champ"><label for="email">Mon email</label><input type="email" id="email" name="email" maxlength="255" required></div>
			${boutons}
		</form></dialog>`;
}

// ---------- Plan de travail ----------

// Une carte du tableau
function carteTache(t) {
	const valide = t.statut === 'VALIDE', correction = t.statut === 'CORRECTION';
	return `
		<article class="tache" data-id="${t.id}" ${valide || correction ? '' : 'draggable="true"'}>
			${nouveau(t)} ${h(t.titre)}
			${t.commentaire ? `<p class="avis">${h(t.commentaire)}</p>` : ''}
			<div class="outils">
				${correction ? `<form data-envoi="statut"><input type="hidden" name="id" value="${t.id}"><input type="hidden" name="statut" value="EN_COURS"><button class="mini plein">Reprendre</button></form>` : ''}
				<div class="paire">
					${valide ? '' : `<button class="mini" title="Modifier la tâche" aria-label="Modifier la tâche" data-ouvrir="fenetreTache" data-id="${t.id}" data-titre="${h(t.titre)}">${icone('editer')}</button>`}
					<form data-envoi="supprimerTache"><input type="hidden" name="id" value="${t.id}"><button class="mini rouge" title="Supprimer la tâche" aria-label="Supprimer la tâche" data-confirmer="Supprimer la tâche « ${h(t.titre)} » ?" ${valide ? 'data-validees="1"' : ''}>${icone('supprimer')}</button></form>
				</div>
			</div>
		</article>`;
}

// Une phase : une ligne du tableau, avec une colonne par statut
function lignePhase(e, statuts) {
	const total = e.taches.length;
	const plie = e.validee && !e.nouveau && !e.taches.some(t => t.nouveau);
	// l'étudiant dépose une tâche dans À faire, En cours ou En revue
	const colonne = code => `
		<div class="case" style="--s: var(--${code})" ${code === 'CORRECTION' || code === 'VALIDE' ? '' : `data-depot="${code}"`}>
			${e.taches.filter(t => t.statut === code).map(carteTache).join('')}
		</div>`;
	return `
		<section class="etape ${e.validee ? 'validee' : ''} ${plie ? 'plie' : ''}">
			<header>
				<button class="plier" aria-label="Plier ou déplier">${icone('bas')}</button>
				<h3>${h(e.titre)}</h3>${nouveau(e)}
				<div class="jauge">${total ? `<i style="--p: ${e.nbreValidees * 100 / total}%"></i><span>${e.nbreValidees} / ${total}</span>` : 'Aucune tâche'}</div>
				<button class="mini ajout" title="Ajouter une tâche" data-ouvrir="fenetreTache" data-id="" data-id-etape="${e.id}">${icone('ajouter')}Tâche</button>
				<div class="paire">
					<button class="mini" title="Modifier la phase" aria-label="Modifier la phase" data-ouvrir="fenetreEtape" data-id="${e.id}" data-titre="${h(e.titre)}">${icone('editer')}</button>
					<form data-envoi="supprimerEtape"><input type="hidden" name="id" value="${e.id}"><button class="mini rouge" title="Supprimer la phase" aria-label="Supprimer la phase" data-confirmer="Supprimer la phase « ${h(e.titre)} » ?" data-taches="${total}" data-validees="${e.nbreValidees}">${icone('supprimer')}</button></form>
				</div>
			</header>
			<div class="rangee">${Object.keys(statuts).map(colonne).join('')}</div>
		</section>`;
}

function vueTaches({ statuts, etapes }) {
	const titres = Object.entries(statuts).map(([code, libelle]) => `<span style="--s: var(--${code})">${h(libelle)}</span>`).join('');
	return `
		<div class="entete">
			<h2>Plan de travail</h2>
			<button class="bouton ajout" data-ouvrir="fenetreEtape" data-id="">${icone('ajouter')}Ajouter une phase</button>
		</div>
		${etapes.length ? `<div class="kanban"><div><div class="rangee statuts">${titres}</div>${etapes.map(e => lignePhase(e, statuts)).join('')}</div></div>`
			: '<p class="vide">Ajoutez une première phase, puis découpez-la en tâches.</p>'}
		<!-- envoyé par app.js quand une carte change de colonne -->
		<form id="deplacer" data-envoi="statut"><input type="hidden" name="id"><input type="hidden" name="statut"></form>
		<dialog id="fenetreEtape"><form data-envoi="etape">
			<h2></h2>
			<input type="hidden" name="id">
			<div class="champ"><label for="titreEtape">Nom de la phase</label><input type="text" id="titreEtape" name="titre" maxlength="100" data-vider required></div>
			${boutons}
		</form></dialog>
		<dialog id="fenetreTache"><form data-envoi="tache">
			<h2></h2>
			<input type="hidden" name="id">
			<input type="hidden" name="idEtape">
			<div class="champ"><label for="titreTache">Nom de la tâche</label><input type="text" id="titreTache" name="titre" maxlength="100" data-vider required></div>
			${boutons}
		</form></dialog>`;
}

// ---------- Mes livrables ----------

function vueLivrables({ livrables }) {
	return `
		<div class="colonnes">
			<section class="bloc carte">
				<header><h2>Livrables déposés</h2></header>
				<ul class="liste" data-page="5">${livrables.map(l => `
					<li>${caseJour(l.dateDepot)}
						<div>
							<b>${h(l.titre)}</b>
							<a class="info" href="${h(l.lien)}" target="_blank" rel="noopener">${icone('lien')}<span>${h(l.lien)}</span></a>
						</div>
						<div class="paire">
							<button class="mini" title="Modifier le livrable" aria-label="Modifier le livrable" data-ouvrir="fenetreLien" data-id="${l.id}" data-titre="${h(l.titre)}" data-lien="${h(l.lien)}">${icone('editer')}</button>
							<form data-envoi="supprimerLivrable"><input type="hidden" name="id" value="${l.id}"><button class="mini rouge" title="Supprimer" aria-label="Supprimer" data-confirmer="Supprimer le livrable « ${h(l.titre)} » ?">${icone('supprimer')}</button></form>
						</div>
					</li>`).join('')}</ul>
				${livrables.length ? '' : '<p class="vide">Aucun livrable déposé.</p>'}
			</section>
			<form class="bloc depot" data-envoi="livrable">
				<h2>Déposer un livrable</h2>
				<div class="champ"><label for="titre">Titre</label><input type="text" id="titre" name="titre" maxlength="100" required></div>
				<div class="champ"><label for="lien">Adresse du lien (GitHub, Drive...)</label><input type="text" id="lien" name="lien" maxlength="255" placeholder="https://" required></div>
				<button class="bouton">Déposer</button>
			</form>
		</div>
		<!-- modifier un livrable -->
		<dialog id="fenetreLien"><form data-envoi="modifierLien">
			<h2></h2>
			<input type="hidden" name="id">
			<div class="champ"><label for="titreLien">Titre</label><input type="text" id="titreLien" name="titre" maxlength="100" required></div>
			<div class="champ"><label for="nouveauLien">Adresse du lien</label><input type="text" id="nouveauLien" name="lien" maxlength="255" required></div>
			${boutons}
		</form></dialog>`;
}
