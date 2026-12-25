package com.marealta.api.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Component
public class AdminAuthFilter extends OncePerRequestFilter {

  private static final String HEADER = "X-Admin-Token";

  private final String expectedToken;

  public AdminAuthFilter(@Value("${app.admin.token:}") String expectedToken) {
    this.expectedToken = expectedToken;
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {

    String path = request.getRequestURI();
    String method = request.getMethod();

    if (HttpMethod.OPTIONS.matches(method) || CorsUtils.isPreFlightRequest(request)) {
      chain.doFilter(request, response);
      return;
    }

    boolean writeToCatalog = (path.equals("/api/parts") || path.startsWith("/api/parts/"))
        && (HttpMethod.POST.matches(method) || HttpMethod.PUT.matches(method)
            || HttpMethod.PATCH.matches(method) || HttpMethod.DELETE.matches(method));
    boolean writeImage = path.equals("/api/images")
        && HttpMethod.POST.matches(method);
    boolean verify = path.equals("/api/admin/verify");

    if (writeToCatalog || writeImage || verify) {
      String provided = request.getHeader(HEADER);
      if (expectedToken.isBlank() || provided == null
          || !MessageDigest.isEqual(expectedToken.getBytes(StandardCharsets.UTF_8),
              provided.getBytes(StandardCharsets.UTF_8))) {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"error\":\"Nao autorizado.\"}");
        return;
      }
    }

    chain.doFilter(request, response);
  }
}
