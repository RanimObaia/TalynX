package com.emploi.services;

import com.emploi.models.CV;
import com.emploi.models.Skill;
import com.emploi.models.User;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

/**
 * Exports a CV to a professionally formatted PDF using iText 5.
 */
public class PDFExportService {

    // ── Fonts ─────────────────────────────────────────────────
    private static final BaseColor ACCENT     = new BaseColor(37, 99, 235);    // blue-600
    private static final BaseColor DARK_GRAY  = new BaseColor(30, 30, 30);
    private static final BaseColor LIGHT_GRAY = new BaseColor(245, 245, 245);
    private static final BaseColor MID_GRAY   = new BaseColor(107, 114, 128);

    /**
     * Generates a PDF for the given CV and saves it to {@code filePath}.
     *
     * @param cv       the CV to export
     * @param user     the owner of the CV
     * @param filePath absolute path where the PDF will be written
     * @throws DocumentException if iText encounters an error
     * @throws IOException       if the file cannot be written
     */
    public void exportToPDF(CV cv, User user, String filePath)
            throws DocumentException, IOException {

        Document document = new Document(PageSize.A4, 50, 50, 60, 50);
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        // ── Header bar ───────────────────────────────────────
        addHeader(document, cv, user);

        // ── Sections ─────────────────────────────────────────
        if (cv.getSummary() != null && !cv.getSummary().isBlank()) {
            addSection(document, "PROFIL", cv.getSummary());
        }

        if (cv.getExperience() != null && !cv.getExperience().isBlank()) {
            addSection(document, "EXPÉRIENCES PROFESSIONNELLES", cv.getExperience());
        }

        if (cv.getEducation() != null && !cv.getEducation().isBlank()) {
            addSection(document, "FORMATION", cv.getEducation());
        }

        if (!cv.getSkills().isEmpty()) {
            addSkillsSection(document, cv);
        }

        if (cv.getLanguages() != null && !cv.getLanguages().isBlank()) {
            addSection(document, "LANGUES", cv.getLanguages());
        }

        if (cv.getHobbies() != null && !cv.getHobbies().isBlank()) {
            addSection(document, "CENTRES D'INTÉRÊT", cv.getHobbies());
        }

        // ── Footer ───────────────────────────────────────────
        addFooter(document, cv);

        document.close();
    }

    // ── Private helpers ───────────────────────────────────────

    private void addHeader(Document doc, CV cv, User user) throws DocumentException {
        // Blue background rectangle via a nested table
        PdfPTable headerTable = new PdfPTable(1);
        headerTable.setWidthPercentage(100);

        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(ACCENT);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(20);

        Font nameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, BaseColor.WHITE);
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.WHITE);
        Font infoFont  = FontFactory.getFont(FontFactory.HELVETICA, 9, new BaseColor(200, 220, 255));

        Paragraph namePara = new Paragraph(
            user.getFullName() != null ? user.getFullName().toUpperCase() : user.getUsername().toUpperCase(),
            nameFont);
        namePara.setSpacingAfter(4);

        Paragraph titlePara = new Paragraph(cv.getTitle(), titleFont);
        titlePara.setSpacingAfter(8);

        StringBuilder contactLine = new StringBuilder();
        if (user.getEmail()   != null) contactLine.append(user.getEmail()).append("  |  ");
        if (user.getPhone()   != null) contactLine.append(user.getPhone()).append("  |  ");
        if (user.getAddress() != null) contactLine.append(user.getAddress());
        Paragraph contactPara = new Paragraph(contactLine.toString().replaceAll("\\s*\\|\\s*$",""), infoFont);

        cell.addElement(namePara);
        cell.addElement(titlePara);
        cell.addElement(contactPara);

        headerTable.addCell(cell);
        doc.add(headerTable);
        doc.add(Chunk.NEWLINE);
    }

    private void addSection(Document doc, String title, String content) throws DocumentException {
        // Section title
        Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, ACCENT);
        Paragraph sectionTitle = new Paragraph(title, sectionFont);
        sectionTitle.setSpacingBefore(12);
        sectionTitle.setSpacingAfter(2);
        doc.add(sectionTitle);

        // Divider line
        LineSeparator line = new LineSeparator(1, 100, ACCENT, Element.ALIGN_LEFT, -2);
        doc.add(new Chunk(line));

        // Content
        Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10, DARK_GRAY);
        Paragraph body = new Paragraph(content.trim(), bodyFont);
        body.setSpacingBefore(6);
        body.setLeading(16);
        doc.add(body);
    }

    private void addSkillsSection(Document doc, CV cv) throws DocumentException {
        Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, ACCENT);
        Paragraph sectionTitle = new Paragraph("COMPÉTENCES", sectionFont);
        sectionTitle.setSpacingBefore(12);
        sectionTitle.setSpacingAfter(2);
        doc.add(sectionTitle);

        LineSeparator line = new LineSeparator(1, 100, ACCENT, Element.ALIGN_LEFT, -2);
        doc.add(new Chunk(line));

        // Skill pills in a table (3 columns)
        PdfPTable skillTable = new PdfPTable(3);
        skillTable.setWidthPercentage(100);
        skillTable.setSpacingBefore(8);

        Font skillFont  = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, DARK_GRAY);
        Font levelFont  = FontFactory.getFont(FontFactory.HELVETICA, 8, MID_GRAY);

        for (Skill skill : cv.getSkills()) {
            PdfPCell cell = new PdfPCell();
            cell.setBackgroundColor(LIGHT_GRAY);
            cell.setBorderColor(new BaseColor(220, 220, 220));
            cell.setBorderWidth(0.5f);
            cell.setPadding(6);

            cell.addElement(new Paragraph(skill.getSkillName(), skillFont));
            cell.addElement(new Paragraph(skill.getLevel(), levelFont));
            skillTable.addCell(cell);
        }
        // Fill incomplete row
        int remainder = cv.getSkills().size() % 3;
        if (remainder != 0) {
            for (int i = 0; i < 3 - remainder; i++) {
                PdfPCell empty = new PdfPCell();
                empty.setBorder(Rectangle.NO_BORDER);
                skillTable.addCell(empty);
            }
        }
        doc.add(skillTable);
    }

    private void addFooter(Document doc, CV cv) throws DocumentException {
        Font footerFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, MID_GRAY);
        String date = cv.getUpdatedAt() != null
            ? cv.getUpdatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            : java.time.LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        Paragraph footer = new Paragraph("CV généré le " + date + " — Plateforme Emploi", footerFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(20);
        doc.add(footer);
    }
}
