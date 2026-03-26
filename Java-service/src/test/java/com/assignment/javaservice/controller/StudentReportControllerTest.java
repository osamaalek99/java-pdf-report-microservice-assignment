package com.assignment.javaservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.assignment.javaservice.client.BackendClient;
import com.assignment.javaservice.service.PdfReportService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StudentReportController.class)
class StudentReportControllerTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  @MockBean private BackendClient backendClient;
  @MockBean private PdfReportService pdfReportService;

  @Test
  void returnsNonEmptyPdfBytes() throws Exception {
    when(backendClient.getStudentById(eq("1"), any(), any()))
        .thenReturn(objectMapper.createObjectNode().put("id", 1).put("name", "Test Student"));
    when(pdfReportService.generateStudentReport(any())).thenReturn(new byte[] {1, 2, 3, 4});

    mockMvc
        .perform(
            get("/api/v1/students/1/report")
                .header("Cookie", "accessToken=abc; refreshToken=def; csrfToken=csrf123")
                .header("X-CSRF-Token", "csrf123"))
        .andExpect(status().isOk())
        .andExpect(content().contentType("application/pdf"))
        .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("student-1-report.pdf")))
        .andExpect(content().bytes(new byte[] {1, 2, 3, 4}));
  }
}

