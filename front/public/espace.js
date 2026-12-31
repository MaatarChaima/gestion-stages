// Espace étudiant : demande les données à l'API, affiche la vue choisie et envoie les formulaires

// Une vue par lien du menu (#stage, #taches, #livrables)
const vues = {
	stage: {
		titre: 'Mon stage',
		nouveautes: '/nouveautes/stage',
		vue: vueStage,
		donnees: async () => {
			const profil = await api.get('/profil');
			const stage = await api.get('/stage');
			const [reunions, observations, entreprises] = await Promise.all(
				[api.get('/reunions'), api.get('/observations'), api.get('/entreprises')]);
			return { profil, stage, reunions, observations, entreprises };
		}
	},
	taches: {
		titre: 'Plan de travail',
		nouveautes: '/nouveautes/taches',
		vue: vueTaches,
		donnees: async () => ({ statuts: await api.get('/statuts'), etapes: await api.get('/etapes') })
	},
	livrables: {
		titre: 'Mes livrables',
		vue: vueLivrables,
		donnees: async () => ({ livrables: await api.get('/livrables') })
	}
};

// Envoi de chaque formulaire : data-envoi="nom", d = champs du formulaire
const envois = {
	stage: async d => {
		await api.put('/stage', { sujet: d.sujet, idEntreprise: d.idEntreprise, dateDebut: d.dateDebut, dateFin: d.dateFin });
		await api.put('/profil', { email: d.email });
	},
	email: d => api.put('/profil', { email: d.email }),
	etape: d => d.id ? api.put('/etapes/' + d.id, { titre: d.titre }) : api.post('/etapes', { titre: d.titre }),
	tache: d => d.id ? api.put('/taches/' + d.id, { titre: d.titre }) : api.post(`/etapes/${d.idEtape}/taches`, { titre: d.titre }),
	statut: d => api.put(`/taches/${d.id}/statut?statut=${d.statut}`),
	supprimerEtape: d => api.delete('/etapes/' + d.id),
	supprimerTache: d => api.delete('/taches/' + d.id),
	supprimerLivrable: d => api.delete('/livrables/' + d.id),
	modifierLien: d => api.put('/livrables/' + d.id, { titre: d.titre, lien: d.lien }),
	livrable: d => api.post('/livrables', { titre: d.titre, lien: d.lien })
};

const vueCourante = () => vues[location.hash.slice(1)] ?? vues.stage;

// Construire le contenu de la vue avec les données de l'API
async function construire(courante, erreur) {
	const main = document.createElement('main');
	main.className = 'contenu';
	try {
		main.innerHTML = (erreur ? alerte(erreur) : '') + courante.vue(await courante.donnees());
	} catch (e) {
		main.innerHTML = alerte(erreur ?? e.message);
		// étudiant sans stage : afficher quand même son profil
		if (courante === vues.stage) main.innerHTML += vueStage({ profil: await api.get('/profil') });
	}
	return main;
}

// Nombre de nouveautés de l'encadrant dans le menu
async function afficherPastilles() {
	const { stage, taches } = await api.get('/nouveautes').catch(() => ({ stage: 0, taches: 0 }));
	for (const [id, n] of [['nbStage', stage], ['nbTaches', taches]]) {
		const pastille = document.getElementById(id);
		pastille.textContent = n;
		pastille.hidden = !n;
	}
}

function remplacerContenu(main, memeVue) {
	const etat = memeVue && lireEtat();
	contenu = empreinte(main);
	document.querySelector('main').replaceWith(main);
	initialiser();
	if (etat) remettreEtat(etat);
}

// Afficher une vue : après un clic dans le menu ou après un envoi
async function afficher(erreur, memeVue = false) {
	const numero = ++demandes;
	const courante = vueCourante();
	try {
		const main = await construire(courante, erreur);
		if (numero !== demandes) return; // une autre vue a été demandée entre-temps
		document.title = document.querySelector('.bandeau h1').textContent = courante.titre;
		remplacerContenu(main, memeVue);
		if (!memeVue) scrollTo(0, 0);
		// les nouveautés affichées maintenant ne le seront plus à la prochaine visite
		if (courante.nouveautes) await api.put(courante.nouveautes).catch(() => {});
		await afficherPastilles();
	} catch (e) {
		document.querySelector('main').innerHTML = alerte(e.message);
	}
}

// Toutes les 4 secondes : afficher ce que l'encadrant a changé
async function actualiserEspace() {
	if (occupe()) return;
	const numero = demandes;
	try {
		const main = await construire(vueCourante());
		if (numero !== demandes || occupe() || main.querySelector('.alerte')) return;
		if (empreinte(main) !== contenu) remplacerContenu(main, true);
		await afficherPastilles();
	} catch { /* serveur arrêté : on réessaie plus tard */ }
}

document.addEventListener('submit', async e => {
	e.preventDefault();
	let erreur;
	try {
		await envois[e.target.dataset.envoi](Object.fromEntries(new FormData(e.target)));
	} catch (ex) {
		erreur = ex.message;
	}
	afficher(erreur, true);
});

document.getElementById('deconnexion').addEventListener('click', e => { e.preventDefault(); deconnecter(); });

// Sans cookie valide, l'API répond 401 et api.js renvoie vers la page de connexion.
// Si le back est arrêté, la page reste affichée avec un message et réessaie toutes les 4 secondes.
function demarrer() {
	api.get('/profil').then(p => {
		document.getElementById('nom').textContent = p.nom;
		window.addEventListener('hashchange', () => afficher());
		afficher();
		setInterval(actualiserEspace, 4000);
	}).catch(e => {
		document.querySelector('main').innerHTML = alerte(e.message);
		setTimeout(demarrer, 4000);
	});
}
demarrer();
