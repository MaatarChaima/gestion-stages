package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import spring.stages.security.JwtUtil;
import spring.stages.service.EnseignantService;

@Controller
public class AccueilController {
	@Autowired
	private EnseignantService enseignantService;
	@Autowired
	private JwtUtil jwtUtil;
	// adresse du conteneur front (espace étudiant)
	@Value("${front.url}")
	private String frontUrl;

	@GetMapping("/login")
	public String login() {
		return "login";
	}

	// Après la connexion (formulaire login.html) : chaque rôle va directement à sa page principale
	@GetMapping({ "/", "/accueil" })
	public String accueil(Authentication authentication, HttpSession session, HttpServletResponse response) {
		String role = "";
		for (GrantedAuthority ga : authentication.getAuthorities()) {
			if (ga.getAuthority().startsWith("ROLE_"))
				role = ga.getAuthority();
		}
		// Etudiant : il reçoit un jeton JWT pour l'API REST et sa session est fermée (mode Stateless)
		if (role.equals("ROLE_ETUDIANT")) {
			response.addHeader(HttpHeaders.SET_COOKIE, jwtUtil.cookie(jwtUtil.generateToken(authentication)).toString());
			session.invalidate();
			// l'espace de l'étudiant est un client séparé (conteneur front) qui utilise l'API REST (CSR)
			return "redirect:" + frontUrl;
		}
		// Administrateur et enseignant : ils restent en session (mode Stateful)
		// le layout utilise le rôle et le nom pour afficher le menu et le profil
		session.setAttribute("role", role);
		session.setAttribute("username", authentication.getName());
		session.setAttribute("nom", "Admin");
		if (role.equals("ROLE_ENSEIGNANT")) {
			session.setAttribute("nom", enseignantService.findByUsername(authentication.getName()).getNomComplet());
			return "redirect:/suivi/index";
		}
		return "redirect:/stage/statistiques";
	}
}
