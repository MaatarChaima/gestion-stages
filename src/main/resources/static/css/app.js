// Menu : mettre en évidence le lien de la page courante
function activerMenu() {
	const chemin = location.pathname;
	for (const lien of document.querySelectorAll('.menu a:not(.logo)')) {
		// espace étudiant : une seule page, la vue est dans l'adresse (#stage)
		if (lien.hash) {
			lien.classList.toggle('actif', lien.hash === (location.hash || '#stage'));
			continue;
		}
		const dossier = lien.pathname.replace(/index$/, '');
		lien.classList.remove('actif');
		const stats = chemin.endsWith('statistiques');
		if (chemin === lien.pathname || (!stats && dossier !== lien.pathname && chemin.startsWith(dossier)))
			lien.classList.add('actif');
	}
}

// Suppression : demander une confirmation dans une fenêtre de la page
const fenetre = document.getElementById('confirmation');
let action = null;
document.addEventListener('click', e => {
	const bouton = e.target.closest('[data-confirmer]');
	if (!bouton) return;
	e.preventDefault();
	const { confirmer, taches, validees } = bouton.dataset;
	document.getElementById('question').textContent = confirmer;
	// avertir quand du travail validé ou d'autres tâches seront perdus
	document.getElementById('detail').textContent =
		(Number(taches) > 0 ? 'Toutes ses tâches seront aussi supprimées. ' : '')
		+ (Number(validees) > 0 ? 'Attention : du travail déjà validé sera perdu. ' : '')
		+ 'Cette action est définitive.';
	action = () => bouton.form ? bouton.form.requestSubmit() : charger(bouton.href);
	fenetre.showModal();
});
document.getElementById('oui')?.addEventListener('click', () => { fenetre.close(); action(); });
document.getElementById('non')?.addEventListener('click', () => fenetre.close());

// Pages : afficher les éléments par groupes, avec des boutons précédent et suivant
function paginer(elements, taille, apres) {
	const icones = document.querySelector('use').getAttribute('href').split('#')[0];
	const fleche = (nom, icone, n, actif) => `<button type="button" aria-label="${nom}" data-n="${n}" ${actif ? '' : 'disabled'}><svg class="icone" aria-hidden="true"><use href="${icones}#${icone}" /></svg></button>`;
	const barre = document.createElement('div');
	barre.className = 'pagination';
	apres.after(barre);
	let choisis = elements, page = 1;
	const afficher = () => {
		const debut = (page - 1) * taille, pages = Math.max(1, Math.ceil(choisis.length / taille));
		for (const e of elements) e.hidden = true;
		for (const e of choisis.slice(debut, debut + taille)) e.hidden = false;
		// trois numéros de page au maximum, autour de la page courante
		const premier = Math.max(1, Math.min(page - 1, pages - 2));
		let numeros = '';
		for (let n = premier; n <= Math.min(premier + 2, pages); n++)
			numeros += `<button type="button" data-n="${n}" class="${n === page ? 'courante' : ''}">${n}</button>`;
		const texte = choisis.length ? `Page ${page} sur ${pages}` : 'Aucun résultat';
		barre.innerHTML = `<span>${texte}</span>` + fleche('Précédent', 'precedent', page - 1, page > 1) + numeros + fleche('Suivant', 'suivant', page + 1, page < pages);
		barre.hidden = pages === 1 && choisis.length > 0; // inutile s'il n'y a qu'une page
	};
	barre.addEventListener('click', e => {
		const bouton = e.target.closest('button');
		if (bouton) { page = Number(bouton.dataset.n); afficher(); }
	});
	// revenir à une page après une mise à jour de l'affichage
	barre.page = () => page;
	barre.aller = n => { page = Math.min(n, Math.max(1, Math.ceil(choisis.length / taille))); afficher(); };
	afficher();
	// fonction appelée après une recherche ou un tri
	return nouveaux => { choisis = nouveaux; page = 1; afficher(); };
}

// Fenêtres : data-ouvrir="id" ouvre la fenêtre et remplit ses champs avec les autres data-...
document.addEventListener('click', e => {
	const bouton = e.target.closest('[data-ouvrir]');
	if (!bouton) return;
	const boite = document.getElementById(bouton.dataset.ouvrir);
	const formulaire = boite.querySelector('form');
	boite.querySelector('h2').textContent = bouton.title || bouton.textContent;
	for (const champ of formulaire.querySelectorAll('[data-vider]')) champ.value = '';
	for (const [nom, valeur] of Object.entries(bouton.dataset))
		if (formulaire.elements[nom]) formulaire.elements[nom].value = valeur;
	boite.showModal();
});
document.addEventListener('click', e => e.target.closest('[data-fermer]')?.closest('dialog').close());

// ---------- Mise à jour sans recharger la page ----------
// Les liens et les formulaires demandent la page au serveur, et seul le contenu est remplacé

// Contenu envoyé par le serveur, sans ce qui change à chaque demande
function empreinte(element) {
	const copie = element.cloneNode(true);
	for (const e of copie.querySelectorAll('.nouveau, [name="_csrf"]')) e.remove();
	return copie.innerHTML;
}

let contenu = '';  // dernier contenu reçu du serveur
let demandes = 0;  // numéro de la dernière action de l'utilisateur

// Garder les recherches, les filtres, les pages et les phases pliées
function lireEtat() {
	const champs = [...document.querySelectorAll('main .chercher input:not([name]), main [data-colonne]')].map(c => c.value);
	const pages = [...document.querySelectorAll('main .pagination')].map(b => b.page?.());
	const phases = new Map([...document.querySelectorAll('.etape')].map(e => [e.querySelector('h3').textContent, e.classList.contains('plie')]));
	const trie = document.querySelector('button.trie');
	const tri = trie && [trie.closest('th').cellIndex, trie.dataset.sens];
	const sans = document.getElementById('sansEncadrant')?.getAttribute('aria-pressed') === 'true';
	return { champs, pages, phases, tri, sans };
}
function remettreEtat({ champs, pages, phases, tri, sans }) {
	if (sans) document.getElementById('sansEncadrant').click();
	if (tri) {
		const bouton = document.querySelectorAll('th')[tri[0]]?.querySelector('[data-trier]');
		bouton?.click();
		if (tri[1] === '-1') bouton?.click();
	}
	document.querySelectorAll('main .chercher input:not([name]), main [data-colonne]').forEach((c, i) => {
		if (!champs[i]) return;
		c.value = champs[i];
		c.dispatchEvent(new Event(c.matches('select') ? 'change' : 'input'));
	});
	document.querySelectorAll('main .pagination').forEach((b, i) => pages[i] > 1 && b.aller?.(pages[i]));
	for (const e of document.querySelectorAll('.etape')) {
		const plie = phases.get(e.querySelector('h3').textContent);
		if (plie !== undefined) e.classList.toggle('plie', plie);
	}
}

function remplacer(page, memePage) {
	const etat = memePage && lireEtat();
	const main = page.querySelector('main');
	contenu = empreinte(main);
	document.title = page.title;
	document.querySelector('.bandeau h1').textContent = page.querySelector('.bandeau h1').textContent;
	document.querySelector('.menu').replaceWith(page.querySelector('.menu'));
	document.querySelector('main').replaceWith(main);
	initialiser();
	if (etat) remettreEtat(etat);
}

// Demander une page (lien) ou envoyer un formulaire, puis afficher la réponse
async function charger(adresse, options = {}, historique = true) {
	const numero = ++demandes;
	try {
		const reponse = await fetch(adresse, options);
		const page = new DOMParser().parseFromString(await reponse.text(), 'text/html');
		if (numero !== demandes) return;
		// page de connexion (session terminée) : navigation normale
		if (!page.querySelector('.page')) return location.href = reponse.url;
		const avant = location.pathname;
		// après un envoi refusé, l'adresse ne change pas
		if (historique && (!options.method || reponse.redirected) && reponse.url !== location.href)
			history.pushState(null, '', reponse.url);
		const memePage = location.pathname === avant;
		remplacer(page, memePage);
		if (!memePage) scrollTo(0, 0);
	} catch {
		location.reload(); // serveur arrêté : le navigateur affiche son message
	}
}

// Pages Thymeleaf seulement : l'espace étudiant (#espace) a son propre JavaScript
const pageServeur = document.querySelector('.page:not(#espace)');
if (pageServeur) {
	document.addEventListener('click', e => {
		const lien = e.target.closest('a[href]');
		if (!lien || e.defaultPrevented || e.ctrlKey || e.shiftKey || e.metaKey) return;
		// la déconnexion et les liens extérieurs restent normaux
		if (lien.target || lien.origin !== location.origin || /logout/.test(lien.pathname)) return;
		e.preventDefault();
		charger(lien.href);
	});
	document.addEventListener('submit', e => {
		const formulaire = e.target;
		if (formulaire.closest('.menu')) return;
		e.preventDefault();
		const donnees = new FormData(formulaire, e.submitter);
		// getAttribute : un champ du formulaire peut s'appeler « action »
		const adresse = formulaire.getAttribute('action') || location.pathname;
		if (formulaire.method === 'get')
			return charger(adresse + '?' + new URLSearchParams(donnees));
		const body = formulaire.enctype === 'multipart/form-data' ? donnees : new URLSearchParams(donnees);
		charger(adresse, { method: 'POST', body });
	});
	window.addEventListener('popstate', () => charger(location.href, {}, false));
	setInterval(actualiser, 4000);
}

// L'utilisateur est en train de saisir, de choisir ou de déplacer quelque chose
function occupe() {
	return document.hidden
		|| document.querySelector('dialog[open], .possible, .modifie, main .formulaire, main .alerte, main .erreur')
		|| document.activeElement.matches('main input, main textarea, main select')
		|| [...document.querySelectorAll('.depot input')].some(i => i.value !== i.defaultValue);
}

// Toutes les 4 secondes : afficher ce que les autres utilisateurs ont changé
async function actualiser() {
	if (occupe()) return;
	const numero = demandes;
	try {
		const reponse = await fetch(location.href, { headers: { 'X-Actualisation': '1' } });
		const page = new DOMParser().parseFromString(await reponse.text(), 'text/html');
		if (numero !== demandes || occupe() || !reponse.ok || !page.querySelector('.page') || page.querySelector('main .alerte')) return;
		if (empreinte(page.querySelector('main')) !== contenu) return remplacer(page, true);
		// même contenu : seules les pastilles du menu peuvent changer
		const pastilles = m => [...m.querySelectorAll('.pastille')].map(p => p.parentNode.textContent).join();
		if (pastilles(page) !== pastilles(document)) {
			document.querySelector('.menu').replaceWith(page.querySelector('.menu'));
			activerMenu();
		}
	} catch { /* serveur arrêté : on réessaie plus tard */ }
}

// ---------- Préparer le contenu affiché (au chargement et après chaque mise à jour) ----------
function initialiser() {
	activerMenu();

	// Listes : recherche et pages
	for (const liste of document.querySelectorAll('[data-page]')) {
		const elements = [...liste.children];
		const taille = Number(liste.dataset.page);
		// les graphiques n'ont une recherche que s'ils dépassent une page
		if (!elements.length || (!liste.matches('.liste') && elements.length <= taille)) continue;
		const changer = paginer(elements, taille, liste);
		const zone = document.createElement('div');
		zone.className = 'chercher';
		const icone = document.querySelector('use').getAttribute('href').split('#')[0] + '#chercher';
		zone.innerHTML = `<svg class="icone" aria-hidden="true"><use href="${icone}" /></svg><input type="search" placeholder="Rechercher" aria-label="Rechercher" />`;
		zone.querySelector('input').addEventListener('input', e =>
			changer(elements.filter(x => x.textContent.toLowerCase().includes(e.target.value.toLowerCase()))));
		liste.before(zone);
	}

	// Phases : plier et déplier
	for (const bouton of document.querySelectorAll('.plier'))
		bouton.addEventListener('click', () => bouton.closest('.etape').classList.toggle('plie'));

	// Tableaux : recherche, filtres par colonne et tri
	const lignes = [...document.querySelectorAll('tbody [data-filtrer]')];
	const valeur = (ligne, n) => ligne.cells[n].dataset.valeur ?? ligne.cells[n].textContent.trim().replace(/\s+/g, ' ');
	const recherche = document.getElementById('filtre');
	const listes = [...document.querySelectorAll('[data-colonne]')];
	const effacer = document.getElementById('effacer');
	const sansEncadrant = document.getElementById('sansEncadrant');
	const changerPage = recherche && paginer(lignes, 6, document.querySelector('.defile'));
	const sansSeulement = () => sansEncadrant?.getAttribute('aria-pressed') === 'true';
	function filtrer() {
		const texte = recherche.value.toLowerCase();
		const choisies = lignes.filter(ligne => [...ligne.cells].some((c, n) => valeur(ligne, n).toLowerCase().includes(texte))
			&& listes.every(l => !l.value || valeur(ligne, l.dataset.colonne) === l.value)
			&& (!sansSeulement() || ligne.querySelector('.manque')));
		changerPage(choisies);
		for (const l of listes) l.classList.toggle('choisi', l.value !== '');
		effacer.hidden = !texte && !sansSeulement() && listes.every(l => !l.value);
		document.getElementById('aucun').hidden = choisies.length > 0 || lignes.length === 0;
	}
	if (recherche) {
		// remplir chaque liste avec les valeurs présentes dans sa colonne
		for (const l of listes) {
			for (const v of new Set(lignes.map(ligne => valeur(ligne, l.dataset.colonne)).sort()))
				if (v !== 'Sans encadrant') l.add(new Option(v, v)); // il a son propre bouton
			l.addEventListener('change', filtrer);
		}
		recherche.addEventListener('input', filtrer);
		sansEncadrant?.addEventListener('click', () => {
			sansEncadrant.setAttribute('aria-pressed', !sansSeulement());
			filtrer();
		});
		effacer.addEventListener('click', () => {
			recherche.value = '';
			for (const l of listes) l.value = '';
			sansEncadrant?.setAttribute('aria-pressed', false);
			filtrer();
		});
		filtrer();
	}
	for (const bouton of document.querySelectorAll('[data-trier]'))
		bouton.addEventListener('click', () => {
			const n = bouton.closest('th').cellIndex;
			const sens = bouton.classList.contains('trie') && bouton.dataset.sens !== '-1' ? -1 : 1;
			document.querySelector('.trie')?.classList.remove('trie');
			bouton.classList.add('trie');
			bouton.dataset.sens = sens;
			lignes.sort((a, b) => sens * valeur(a, n).localeCompare(valeur(b, n), 'fr', { numeric: true }));
			for (const ligne of lignes) ligne.parentNode.append(ligne);
			filtrer();
		});

	// Affectation : afficher le bouton quand l'encadrant choisi change
	for (const formulaire of document.querySelectorAll('.affecter'))
		formulaire.addEventListener('change', () => formulaire.classList.add('modifie'));

	// Plan de travail : glisser une carte dans une autre colonne de la même phase
	let carte = null;
	for (const tache of document.querySelectorAll('.tache[draggable]')) {
		const colonnes = [...tache.closest('.rangee').querySelectorAll('[data-depot]')].filter(c => c !== tache.parentNode);
		tache.addEventListener('dragstart', () => {
			carte = tache;
			for (const c of colonnes) c.classList.add('possible'); // montrer où déposer la carte
		});
		tache.addEventListener('dragend', () => {
			for (const c of colonnes) c.classList.remove('possible', 'survol');
		});
	}
	for (const colonne of document.querySelectorAll('[data-depot]')) {
		colonne.addEventListener('dragover', e => {
			if (!colonne.classList.contains('possible')) return;
			e.preventDefault();
			colonne.classList.add('survol');
		});
		colonne.addEventListener('dragleave', () => colonne.classList.remove('survol'));
		colonne.addEventListener('drop', e => {
			e.preventDefault();
			// Correction demande un motif, les autres colonnes changent directement le statut
			const correction = colonne.dataset.depot === 'CORRECTION';
			const formulaire = document.querySelector(correction ? '#fenetreCorrection form' : '#deplacer');
			formulaire.elements.id.value = carte.dataset.id;
			if (correction) return document.getElementById('fenetreCorrection').showModal();
			if (formulaire.elements.statut) formulaire.elements.statut.value = colonne.dataset.depot;
			formulaire.requestSubmit();
		});
	}

	// Graphiques en anneau : compter puis dessiner les parts de la légende
	for (const l of document.querySelectorAll('#situation .legende span')) {
		l.dataset.n = document.querySelectorAll(`.frise [data-situation="${l.dataset.situation}"]`).length;
		l.querySelector('b').textContent = l.dataset.n;
		l.hidden = l.dataset.n === '0';
	}
	for (const graphique of document.querySelectorAll('.graphique:has(.donut)')) {
		const parts = [...graphique.querySelectorAll('[data-n]')];
		const total = parts.reduce((somme, p) => somme + Number(p.dataset.n), 0);
		let fin = 0;
		const couleurs = parts.map(p => {
			const debut = fin;
			fin += p.dataset.n * 100 / total;
			return `${getComputedStyle(p).getPropertyValue('--s')} ${debut}% ${fin}%`;
		});
		if (total) graphique.querySelector('.donut').style.setProperty('--parts', `conic-gradient(${couleurs})`);
	}

	// Statistiques : placer chaque stage sur la frise du premier au dernier jour
	const frise = document.querySelector('.frise');
	if (frise) {
		const durees = [...frise.querySelectorAll('.duree')];
		const debut = new Date(Math.min(...durees.map(d => new Date(d.dataset.debut))));
		const fin = new Date(Math.max(...durees.map(d => new Date(d.dataset.fin))));
		debut.setDate(1);
		fin.setMonth(fin.getMonth() + 1, 1);
		const position = date => (new Date(date) - debut) * 100 / (fin - debut);
		for (const d of durees) {
			d.style.left = position(d.dataset.debut) + '%';
			d.style.width = position(d.dataset.fin) - position(d.dataset.debut) + '%';
		}
		const ajouter = (classe, date, texte) => {
			const trait = document.createElement('div');
			trait.className = classe;
			trait.textContent = texte;
			trait.style.left = position(date) + '%';
			frise.prepend(trait);
		};
		for (const m = new Date(debut); m < fin; m.setMonth(m.getMonth() + 1))
			ajouter('mois', m, m.toLocaleDateString('fr', { month: 'short' }));
		// nombre de stages qui finissent chaque mois
		const compte = [];
		for (const m = new Date(debut); m < fin; m.setMonth(m.getMonth() + 1)) {
			const n = durees.filter(d => d.dataset.fin.startsWith(`${m.getFullYear()}-${String(m.getMonth() + 1).padStart(2, '0')}`)).length;
			if (n || compte.length) compte.push([m.toLocaleDateString('fr', { month: 'short' }), n]);
		}
		const maximum = Math.max(...compte.map(x => x[1]));
		document.getElementById('fins').innerHTML = compte.map(([mois, n]) =>
			`<div class="${n ? '' : 'zero'}" style="--h: ${n * 80 / maximum}"><b>${n}</b><span>${mois}</span></div>`).join('');
		const maintenant = new Date();
		if (maintenant > debut && maintenant < fin) ajouter('auj', maintenant, '');
	}
}
if (pageServeur) {
	contenu = empreinte(document.querySelector('main'));
	initialiser();
}

// Connexion : afficher ou cacher le mot de passe
document.getElementById('voir')?.addEventListener('click', () => {
	const champ = document.getElementById('password');
	champ.type = champ.type === 'password' ? 'text' : 'password';
});
