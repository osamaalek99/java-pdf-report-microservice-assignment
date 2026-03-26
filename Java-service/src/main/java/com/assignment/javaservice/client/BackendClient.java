package com.assignment.javaservice.client;

import com.assignment.javaservice.config.BackendProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@Component
public class BackendClient {
  private final BackendProperties backendProperties;
  private final BackendSessionManager sessionManager;
  private final RestTemplate restTemplate;
  private final ObjectMapper objectMapper;

  public BackendClient(
      BackendProperties backendProperties, BackendSessionManager sessionManager, ObjectMapper objectMapper) {
    this.backendProperties = backendProperties;
    this.sessionManager = sessionManager;
    this.objectMapper = objectMapper;
    this.restTemplate = new RestTemplateBuilder().build();
  }

  public JsonNode getStudentById(String id) {
    return withRetry(() -> doGetStudentById(id));
  }

  private JsonNode doGetStudentById(String id) {
    BackendSession session = sessionManager.getOrLogin();
    URI uri = URI.create(backendProperties.baseUrl() + "/students/" + id);

    try {
      HttpHeaders headers = new HttpHeaders();
      headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
      headers.set(HttpHeaders.COOKIE, session.cookieHeader());
      headers.set("X-CSRF-Token", session.csrfToken());
      HttpEntity<Void> entity = new HttpEntity<>(headers);

      String body = restTemplate.exchange(uri, HttpMethod.GET, entity, String.class).getBody();
      return objectMapper.readTree(body == null ? "{}" : body);
    } catch (HttpStatusCodeException e) {
      if (e.getStatusCode().value() == 404) {
        throw new BackendNotFoundException();
      }
      throw new BackendCallFailedException(e.getStatusCode().value());
    } catch (Exception e) {
      throw new BackendUnavailableException("Failed to call backend");
    }
  }

  private JsonNode withRetry(SupplierWithException<JsonNode> action) {
    try {
      return action.get();
    } catch (BackendCallFailedException e) {
      if (isAuthOrCsrfFailure(e.statusCode())) {
        sessionManager.clear();
        return action.get();
      }
      throw e;
    }
  }

  private static boolean isAuthOrCsrfFailure(int statusCode) {
    return statusCode == HttpStatus.UNAUTHORIZED.value()
        || statusCode == HttpStatus.FORBIDDEN.value()
        || statusCode == HttpStatus.BAD_REQUEST.value();
  }

  @FunctionalInterface
  private interface SupplierWithException<T> {
    T get();
  }
}
