package spring.stages.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import spring.stages.model.Role;
import spring.stages.model.User;
import spring.stages.repository.RoleRepository;
import spring.stages.repository.UserRepository;

@Service
public class CompteService {
	@Autowired // pour l'injection de dépendances
	private UserRepository userRepos;
	@Autowired
	private RoleRepository roleRepos;
	@Autowired
	private PasswordEncoder passwordEncoder;

	// Préparer un compte de connexion avec un rôle (ADMIN, ENSEIGNANT ou ETUDIANT)
	public User creerCompte(String username, String password, String nomRole) {
		if (username.isBlank() || password.isBlank())
			throw new IllegalArgumentException("Le login et le mot de passe sont obligatoires");
		if (userRepos.existsById(username))
			throw new IllegalArgumentException("Ce login existe déjà");
		Role role = roleRepos.findById(nomRole).get();
		return new User(username, passwordEncoder.encode(password), true, List.of(role));
	}
}
