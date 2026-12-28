package spring.stages.security;

import java.io.IOException;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Filtre utilisé seulement par la partie API (voir SecurityConfig)
public class JwtTokenFilter extends OncePerRequestFilter {

	// nom du cookie qui contient le jeton
	public static final String COOKIE = "jwt";

	private final JwtUtil jwtUtil;

	public JwtTokenFilter(JwtUtil jwtUtil) {
		this.jwtUtil = jwtUtil;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {
		String jeton = lireJeton(request);
		if (jeton != null) {
			try {
				// Jeton valide : l'utilisateur est authentifié pour CETTE requête
				SecurityContextHolder.getContext().setAuthentication(jwtUtil.getAuthentication(jeton));
			} catch (JwtException | IllegalArgumentException e) {
				// Jeton modifié, expiré ou mal formé : aucune authentification
				SecurityContextHolder.clearContext();
			}
		}
		filterChain.doFilter(request, response);
	}

	// Le jeton vient du cookie HttpOnly (navigateur) ou de l'en-tête "Authorization: Bearer" (Postman)
	private String lireJeton(HttpServletRequest request) {
		if (request.getCookies() != null) {
			for (Cookie cookie : request.getCookies()) {
				if (COOKIE.equals(cookie.getName())) return cookie.getValue();
			}
		}
		String header = request.getHeader("Authorization");
		return header != null && header.startsWith("Bearer ") ? header.substring(7) : null;
	}
}
