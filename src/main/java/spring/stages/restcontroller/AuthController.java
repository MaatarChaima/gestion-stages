package spring.stages.restcontroller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import spring.stages.security.JwtUtil;

// Connexion au service web (tests avec ARC ou Postman) et déconnexion de l'espace étudiant
@RestController
@RequestMapping("/auth")
public class AuthController {
	@Autowired
	private AuthenticationManager authenticationManager;
	@Autowired
	private JwtUtil jwtUtil;

	// http://localhost:8080/auth/login (POST, x-www-form-urlencoded)
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestParam String username, @RequestParam String password) {
		try {
			// Vérifier le login et le mot de passe dans la BD
			Authentication auth = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(username, password));
			String jeton = jwtUtil.generateToken(auth);
			// le jeton est renvoyé dans la réponse (en-tête Bearer, comme au TP) et dans le cookie HttpOnly
			return ResponseEntity.ok()
					.header(HttpHeaders.SET_COOKIE, jwtUtil.cookie(jeton).toString())
					.body(jeton);
		} catch (AuthenticationException e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Login ou mot de passe incorrect");
		}
	}

	// http://localhost:8080/auth/logout (POST) : supprimer le cookie
	@PostMapping("/logout")
	public ResponseEntity<Void> logout() {
		return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, jwtUtil.cookie("", 0).toString()).build();
	}
}
