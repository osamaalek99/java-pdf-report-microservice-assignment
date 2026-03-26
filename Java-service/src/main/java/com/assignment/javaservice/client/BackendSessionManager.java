package com.assignment.javaservice.client;

import com.assignment.javaservice.config.BackendProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.boot.web.client.RestTemplateBuilder;

@Component
public class BackendSessionManager {
  private final BackendProperties backendProperties;
  private final RestTemplate restTemplate;
  private final AtomicReference<BackendSession> cachedSession = new AtomicReference<>();

  public BackendSessionManager(BackendProperties backendProperties) {
    this.backendProperties = backendProperties;
    this.restTemplate = new RestTemplateBuilder().build();
  }

  public BackendSession getOrLogin() {
    BackendSession existing = cachedSession.get();
    if (existing != null) return existing;
    BackendSession created = login();
    cachedSession.set(created);
    return created;
  }

  public void clear() {
    cachedSession.set(null);
  }

  private BackendSession login() {
    URI uri = URI.create(backendProperties.baseUrl() + "/auth/login");
    LoginRequest request = new LoginRequest(backendProperties.username(), backendProperties.password());

    try {
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);
      HttpEntity<LoginRequest> entity = new HttpEntity<>(request, headers);

      ResponseEntity<String> response = restTemplate.postForEntity(uri, entity, String.class);

      List<String> setCookies = response.getHeaders().get(HttpHeaders.SET_COOKIE);
      if (setCookies == null || setCookies.isEmpty()) {
        throw new BackendUnavailableException("Backend login did not return cookies");
      }

      Map<String, String> cookies = parseCookies(setCookies);
      String accessToken = cookies.get("accessToken");
      String refreshToken = cookies.get("refreshToken");
      String csrfToken = cookies.get("csrfToken");

      if (accessToken == null || refreshToken == null || csrfToken == null) {
        throw new BackendUnavailableException("Backend login missing required cookies");
      }

      String cookieHeader =
          "accessToken=" + accessToken + "; refreshToken=" + refreshToken + "; csrfToken=" + csrfToken;
      return new BackendSession(cookieHeader, csrfToken, Instant.now());
    } catch (HttpStatusCodeException e) {
      throw new BackendUnavailableException("Backend login failed with status " + e.getStatusCode().value());
    } catch (Exception e) {
      throw new BackendUnavailableException("Backend login failed");
    }
  }

  private static Map<String, String> parseCookies(List<String> setCookies) {
    Map<String, String> out = new HashMap<>();
    for (String header : setCookies) {
      if (header == null) continue;
      String[] parts = header.split(";", 2);
      String[] kv = parts[0].split("=", 2);
      if (kv.length != 2) continue;
      out.put(kv[0].trim(), kv[1]);
    }
    return out;
  }

  private record LoginRequest(@JsonProperty("username") String username, @JsonProperty("password") String password) {}
}
