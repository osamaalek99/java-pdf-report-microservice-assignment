package com.assignment.javaservice.client;

import com.assignment.javaservice.config.BackendProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@Component
public class BackendClient {
  private final BackendProperties backendProperties;
  private final RestTemplate restTemplate;
  private final ObjectMapper objectMapper;

  public BackendClient(
      BackendProperties backendProperties, ObjectMapper objectMapper) {
    this.backendProperties = backendProperties;
    this.objectMapper = objectMapper;
    this.restTemplate = new RestTemplateBuilder().build();
  }

  public JsonNode getStudentById(String id, String cookieHeader, String csrfToken) {
    return doGetStudentById(id, cookieHeader, csrfToken);
  }

  private JsonNode doGetStudentById(String id, String cookieHeader, String csrfToken) {
    URI uri = URI.create(backendProperties.baseUrl() + "/students/" + id);

    try {
      HttpHeaders headers = new HttpHeaders();
      headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
      headers.set(HttpHeaders.COOKIE, cookieHeader);
      headers.set("X-CSRF-Token", csrfToken);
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
}
