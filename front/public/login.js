// Connexion de l'étudiant avec l'API REST : le back renvoie le jeton JWT dans un cookie HttpOnly
const formulaire = document.getElementById('connexion');
const erreur = document.getElementById('erreur');

function afficherErreur(message) {
	erreur.textContent = message;
	erreur.hidden = false;
}

formulaire.addEventListener('submit', async e => {
	e.preventDefault();
	erreur.hidden = true;
	try {
		const reponse = await fetch('/auth/login', { method: 'POST', body: new URLSearchParams(new FormData(formulaire)) });
		if (reponse.status === 401) return afficherErreur("Nom d'utilisateur ou mot de passe incorrect");
		if (!reponse.ok) return afficherErreur('Le serveur ne répond pas. Réessayez dans un instant.');
		// cet espace est réservé aux étudiants : l'API répond 403 pour les autres rôles
		const profil = await fetch('/api/profil');
		if (profil.status === 403) {
			await fetch('/auth/logout', { method: 'POST' });
			return afficherErreur('Cet espace est réservé aux étudiants. L’administrateur et l’enseignant se connectent sur l’application web (port 8080).');
		}
		location.href = '/';
	} catch {
		afficherErreur('Le serveur ne répond pas. Réessayez dans un instant.');
	}
});
