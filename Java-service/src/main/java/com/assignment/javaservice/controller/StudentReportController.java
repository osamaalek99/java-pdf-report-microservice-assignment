package com.assignment.javaservice.controller;

import com.assignment.javaservice.client.BackendCallFailedException;
import com.assignment.javaservice.client.BackendClient;
import com.assignment.javaservice.client.BackendNotFoundException;
import com.assignment.javaservice.client.BackendUnavailableException;
import com.assignment.javaservice.service.PdfReportService;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/students")
public class StudentReportController {
  private final BackendClient backendClient;
  private final PdfReportService pdfReportService;

  public StudentReportController(BackendClient backendClient, PdfReportService pdfReportService) {
    this.backendClient = backendClient;
    this.pdfReportService = pdfReportService;
  }

  @GetMapping("/{id}/report")
  public ResponseEntity<?> getStudentReport(@PathVariable("id") String id) {
    try {
      JsonNode student = backendClient.getStudentById(id);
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
}

