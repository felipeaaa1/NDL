package com.ndlcommerce.adapters.in.web.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.ndlcommerce.application.port.in.UserAuthenticationInputBoundary;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class SecurityFilter extends OncePerRequestFilter {

  private final TokenService tokenService;

  private final UserAuthenticationInputBoundary userAuthentication;

  public SecurityFilter(
      TokenService tokenService, UserAuthenticationInputBoundary userAuthentication) {
    this.tokenService = tokenService;
    this.userAuthentication = userAuthentication;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    var token = this.recoverToken(request);
    try {
      if (token != null) {
        String login = tokenService.validateToken(token);
        if (login != null) {
          userAuthentication
              .findActiveByLogin(login)
              .map(AuthenticatedUser::new)
              .ifPresent(
                  user ->
                      SecurityContextHolder.getContext()
                          .setAuthentication(
                              new UsernamePasswordAuthenticationToken(
                                  user, null, user.getAuthorities())));
        }
      }
      filterChain.doFilter(request, response);
    } catch (JWTVerificationException e) {
      response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
      response.setContentType("application/json");
      response.setCharacterEncoding("UTF-8");

      response
          .getWriter()
          .write(
              """
        {
          "status": 401,
          "message": "%s"
        }
    """
                  .formatted(e.getMessage()));

      return;
    }
  }

  private String recoverToken(HttpServletRequest request) {
    String authHeader = request.getHeader("Authorization");
    if (authHeader == null) return null;
    return authHeader.replace("Bearer ", "");
  }
}
