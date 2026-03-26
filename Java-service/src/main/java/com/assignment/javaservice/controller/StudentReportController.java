package com.assignment.javaservice.controller;

import com.assignment.javaservice.client.BackendCallFailedException;
import com.assignment.javaservice.client.BackendClient;
import com.assignment.javaservice.client.BackendNotFoundException;
import com.assignment.javaservice.client.BackendUnavailableException;
import com.assignment.javaservice.service.PdfReportService;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestHeader;

@RestController
@RequestMapping("/api/v1/students")
public class StudentReportController {
  private final BackendClient backendClient;
  private final PdfReportService pdfReportService;
  private final String reportServiceToken;

  public StudentReportController(
      BackendClient backendClient,
      PdfReportService pdfReportService,
      @Value("${report.service-token:}") String reportServiceToken) {
    this.backendClient = backendClient;
    this.pdfReportService = pdfReportService;
    this.reportServiceToken = reportServiceToken == null ? "" : reportServiceToken;
  }

  @GetMapping("/{id}/report")
  public ResponseEntity<?> getStudentReport(
      @PathVariable("id") String id,
      @RequestHeader(value = "X-Report-Service-Token", required = false) String providedToken,
      @RequestHeader(value = "Cookie", required = false) String cookieHeader,
      @RequestHeader(value = "X-CSRF-Token", required = false) String csrfToken) {
    try {
      if (!reportServiceToken.isBlank()) {
        if (providedToken == null || !reportServiceToken.equals(providedToken)) {
          return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
      }

      if (cookieHeader == null || cookieHeader.isBlank() || csrfToken == null || csrfToken.isBlank()) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Missing auth headers"));
      }

      JsonNode student = backendClient.getStudentById(id, cookieHeader, csrfToken);
      byte[] pdf = pdfReportService.generateStudentReport(student);

      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_PDF);
      headers.setContentDisposition(ContentDisposition.attachment().filename("student-" + id + "-report.pdf").build());
      return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    } catch (BackendNotFoundException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Student not found"));
    } catch (BackendUnavailableException e) {
      return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of("error", e.getMessage()));
    } catch (BackendCallFailedException e) {
      return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
          .body(Map.of("error", "Backend call failed", "status", e.statusCode()));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Failed to generate report"));
    }
  }

  @PostMapping("/report")
  public ResponseEntity<?> createStudentReport(
      @RequestHeader(value = "X-Report-Service-Token", required = false) String providedToken,
      @RequestBody(required = false) JsonNode student) {
    try {
      if (!reportServiceToken.isBlank()) {
        if (providedToken == null || !reportServiceToken.equals(providedToken)) {
          return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
      }

      if (student == null || student.isNull() || student.isMissingNode()) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Missing student payload"));
      }

      byte[] pdf = pdfReportService.generateStudentReport(student);
      String id = student.hasNonNull("id") ? student.get("id").asText() : "unknown";

      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_PDF);
      headers.setContentDisposition(
          ContentDisposition.attachment().filename("student-" + id + "-report.pdf").build());
      return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Failed to generate report"));
    }
  }
}
