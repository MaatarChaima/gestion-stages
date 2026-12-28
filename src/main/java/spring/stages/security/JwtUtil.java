package spring.stages.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

	private final SecretKey key;
	private final long expiration;

	public JwtUtil(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration}") long expiration) {
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.expiration = expiration;
	}

	// Générer un jeton JWT (nom + rôles + dates)
	public String generateToken(String username, List<String> roles) {
		return Jwts.builder()
				.subject(username)
				.claim("roles", roles)
				.issuedAt(new Date())
				.expiration(new Date(System.currentTimeMillis() + expiration))
				.signWith(key)
				.compact();
	}

	// Jeton de l'utilisateur authentifié : seulement les rôles ROLE_... (sans FACTOR_PASSWORD)
	public String generateToken(Authentication auth) {
		List<String> roles = auth.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.filter(a -> a.startsWith("ROLE_"))
				.toList();
		return generateToken(auth.getName(), roles);
	}

	// Cookie du jeton : HttpOnly (invisible pour le JavaScript), SameSite=Strict (protection CSRF),
	// envoyé seulement aux adresses /api. Un jeton vide avec une durée 0 supprime le cookie.
	public ResponseCookie cookie(String jeton, long dureeSecondes) {
		return ResponseCookie.from(JwtTokenFilter.COOKIE, jeton)
				.httpOnly(true)
				.sameSite("Strict")
				.path("/api")
				.maxAge(dureeSecondes)
				.build();
	}

	// Cookie de connexion : même durée que le jeton
	public ResponseCookie cookie(String jeton) {
		return cookie(jeton, expiration / 1000);
	}

	// Vérifier la signature et la date d'expiration, puis construire l'objet Authentication
	public Authentication getAuthentication(String token) {
		Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
		List<?> roles = claims.get("roles", List.class);
		List<GrantedAuthority> authorities = roles.stream()
				.map(role -> new SimpleGrantedAuthority(role.toString()))
				.collect(Collectors.toList());
		return new UsernamePasswordAuthenticationToken(claims.getSubject(), null, authorities);
	}
}
