package com.acme.cars.config;

import com.acme.cars.service.TokenService;
import com.auth0.jwt.exceptions.JWTVerificationException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Lê o token JWT do header Authorization em cada requisição.
 * Se o token for válido, marca a requisição como autenticada.
 * Se não houver token ou ele for inválido, a requisição segue sem autenticação
 * e o SecurityConfig devolve 401 para as rotas protegidas.
 */
@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final TokenService tokenService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer")) {
            try {
                String usuarioId = tokenService.getUsuario(tokenService.isValid(header));
                var autenticacao = new UsernamePasswordAuthenticationToken(usuarioId, null, List.of());
                SecurityContextHolder.getContext().setAuthentication(autenticacao);
            } catch (JWTVerificationException e) {
                // Token expirado ou com assinatura inválida: segue sem autenticação
            }
        }
        chain.doFilter(request, response);
    }
}
