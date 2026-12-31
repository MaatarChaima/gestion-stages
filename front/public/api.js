// Client de l'API REST : le navigateur ajoute lui-même le cookie HttpOnly qui contient le jeton JWT

// Supprimer le cookie du jeton et revenir à la page de connexion
async function deconnecter() {
	await fetch('/auth/logout', { method: 'POST' }).catch(() => {});
	location.href = '/login.html';
}

// Bandeau affiché tant que le back ne répond pas
function etatServeur(joignable) {
	const bandeau = document.getElementById('horsLigne');
	if (bandeau) bandeau.hidden = joignable;
}

async function demander(method, adresse, donnees) {
	const options = {
		method,
		headers: { 'Accept': 'application/json' }
	};
	if (donnees) {
		options.headers['Content-Type'] = 'application/json';
		options.body = JSON.stringify(donnees);
	}
	let reponse;
	try {
		reponse = await fetch('/api' + adresse, options);
	} catch {
		etatServeur(false);
		throw new Error('Le serveur ne répond pas. L’espace se mettra à jour dès son retour.');
	}
	// le conteneur front répond 502 ou 504 quand le back est arrêté
	const joignable = ![502, 503, 504].includes(reponse.status);
	etatServeur(joignable);
	if (!joignable) throw new Error('Le serveur ne répond pas. L’espace se mettra à jour dès son retour.');
	if (reponse.status === 401) deconnecter(); // jeton absent, modifié ou expiré
	if (reponse.status === 403) throw new Error('Accès refusé : cet espace est réservé aux étudiants.');
	if (!reponse.ok) {
		// message envoyé par ErreurRESTController (400 ou 404)
		const erreur = await reponse.json().catch(() => ({}));
		throw new Error(erreur.message ?? 'Erreur ' + reponse.status + " renvoyée par l'API.");
	}
	return reponse;
}

const api = {
	get: async adresse => (await demander('GET', adresse)).json(),
	post: (adresse, donnees) => demander('POST', adresse, donnees),
	put: (adresse, donnees) => demander('PUT', adresse, donnees),
	delete: adresse => demander('DELETE', adresse)
};
