package com.assignment.javaservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;

@Service
public class PdfReportService {
  private static final float MARGIN = 50f;
  private static final float FONT_SIZE = 11f;
  private static final float LINE_HEIGHT = 14f;

  public byte[] generateStudentReport(JsonNode student) {
    try (PDDocument document = new PDDocument()) {
      PDPage page = new PDPage(PDRectangle.LETTER);
      document.addPage(page);

      List<String> lines = buildLines(student);
      writeLines(document, page, lines);

      ByteArrayOutputStream out = new ByteArrayOutputStream();
      document.save(out);
      return out.toByteArray();
    } catch (Exception e) {
      throw new RuntimeException("Failed to generate PDF");
    }
  }

  private static List<String> buildLines(JsonNode student) {
    Map<String, String> fields = new LinkedHashMap<>();
    fields.put("ID", text(student, "id"));
    fields.put("Name", text(student, "name"));
    fields.put("Email", text(student, "email"));
    fields.put("Class", text(student, "class"));
    fields.put("Section", text(student, "section"));
    fields.put("Roll", text(student, "roll"));
    fields.put("Phone", text(student, "phone"));
    fields.put("Gender", text(student, "gender"));
    fields.put("DOB", text(student, "dob"));
    fields.put("Admission Date", text(student, "admissionDate"));
    fields.put("System Access", text(student, "systemAccess"));
    fields.put("Reporter Name", text(student, "reporterName"));
    fields.put("Father Name", text(student, "fatherName"));
    fields.put("Father Phone", text(student, "fatherPhone"));
    fields.put("Mother Name", text(student, "motherName"));
    fields.put("Mother Phone", text(student, "motherPhone"));
    fields.put("Guardian Name", text(student, "guardianName"));
    fields.put("Guardian Phone", text(student, "guardianPhone"));
    fields.put("Relation Of Guardian", text(student, "relationOfGuardian"));
    fields.put("Current Address", text(student, "currentAddress"));
    fields.put("Permanent Address", text(student, "permanentAddress"));

    List<String> lines = new ArrayList<>();
    lines.add("Student Report");
    lines.add("");
    for (Map.Entry<String, String> entry : fields.entrySet()) {
      if (entry.getValue() == null || entry.getValue().isBlank()) continue;
      lines.add(entry.getKey() + ": " + entry.getValue());
    }

    return lines;
  }

  private static String text(JsonNode node, String key) {
    JsonNode value = node.get(key);
    if (value == null || value.isNull() || value.isMissingNode()) return "";
    return value.asText("");
  }

  private static void writeLines(PDDocument document, PDPage firstPage, List<String> lines) throws Exception {
    PDPage page = firstPage;
    PDRectangle box = page.getMediaBox();
    float y = box.getHeight() - MARGIN;
    float maxWidth = box.getWidth() - (MARGIN * 2);

    PDPageContentStream content = new PDPageContentStream(document, page);
    content.beginText();
    content.setFont(PDType1Font.HELVETICA, FONT_SIZE);
    content.newLineAtOffset(MARGIN, y);

    for (String line : lines) {
      List<String> wrapped = wrap(line, maxWidth);
      for (String w : wrapped) {
        if (y <= MARGIN + LINE_HEIGHT) {
          content.endText();
          content.close();

          page = new PDPage(PDRectangle.LETTER);
          document.addPage(page);
          box = page.getMediaBox();
          y = box.getHeight() - MARGIN;
          maxWidth = box.getWidth() - (MARGIN * 2);

          content = new PDPageContentStream(document, page);
          content.beginText();
          content.setFont(PDType1Font.HELVETICA, FONT_SIZE);
          content.newLineAtOffset(MARGIN, y);
        }

        content.showText(w);
        content.newLineAtOffset(0, -LINE_HEIGHT);
        y -= LINE_HEIGHT;
      }
    }

    content.endText();
    content.close();
  }

  private static List<String> wrap(String text, float maxWidth) throws Exception {
    if (text == null) return List.of("");
    if (text.isBlank()) return List.of("");

    List<String> out = new ArrayList<>();
    String[] words = text.split("\\s+");
    StringBuilder line = new StringBuilder();
    for (String word : words) {
      String candidate = line.length() == 0 ? word : line + " " + word;
      float width = PDType1Font.HELVETICA.getStringWidth(candidate) / 1000f * FONT_SIZE;
      if (width <= maxWidth) {
        line.setLength(0);
        line.append(candidate);
      } else {
        if (line.length() != 0) out.add(line.toString());
        line.setLength(0);
        line.append(word);
      }
    }
    if (line.length() != 0) out.add(line.toString());
    return out;
  }
}
