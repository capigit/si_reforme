package com.ctsprfp.backend.reports;

import com.ctsprfp.backend.actions.Action;
import com.ctsprfp.backend.reformes.Reforme;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PdfExportService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
    private static final Font SECTION_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
    private static final Font LABEL_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
    private static final Font TEXT_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10);
    private static final Font HEADER_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);

    public byte[] exportSynthese(Reforme r, List<Action> actions) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 36, 36, 54, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            document.add(new Paragraph("Synthèse de réforme — CTSP-RFP", TITLE_FONT));
            document.add(new Paragraph(r.getIntitule(), SECTION_FONT));
            document.add(blankLine());

            PdfPTable infos = new PdfPTable(2);
            infos.setWidthPercentage(100);
            infos.setWidths(new float[]{1, 2});
            addRow(infos, "Axe stratégique", nullSafe(r.getAxeStrategique() != null ? r.getAxeStrategique().getNom() : null));
            addRow(infos, "Pôle responsable", r.getPole().getNom());
            addRow(infos, "Structure porteuse", nullSafe(r.getStructurePorteuse() != null ? r.getStructurePorteuse().getNom() : null));
            addRow(infos, "Responsable", nullSafe(r.getResponsable() != null ? r.getResponsable().getNomComplet() : null));
            addRow(infos, "Date de début", r.getDateDebut() != null ? r.getDateDebut().format(DATE_FORMAT) : "-");
            addRow(infos, "Date de fin prévue", r.getDateFinPrevue() != null ? r.getDateFinPrevue().format(DATE_FORMAT) : "-");
            addRow(infos, "Date de fin réelle", r.getDateFinReelle() != null ? r.getDateFinReelle().format(DATE_FORMAT) : "-");
            addRow(infos, "Statut", r.getStatut().name());
            addRow(infos, "Niveau d'avancement", r.getNiveauAvancement() + " %");
            document.add(infos);

            document.add(blankLine());
            document.add(new Paragraph("Description", SECTION_FONT));
            document.add(new Paragraph(nullSafe(r.getDescription()), TEXT_FONT));

            document.add(blankLine());
            document.add(new Paragraph("Actions et jalons", SECTION_FONT));
            document.add(blankLine());

            PdfPTable actionsTable = new PdfPTable(4);
            actionsTable.setWidthPercentage(100);
            actionsTable.setWidths(new float[]{2.5f, 1.5f, 1f, 1.2f});
            addHeaderCell(actionsTable, "Intitulé");
            addHeaderCell(actionsTable, "Responsable");
            addHeaderCell(actionsTable, "Échéance");
            addHeaderCell(actionsTable, "État");
            for (Action a : actions) {
                actionsTable.addCell(cell(a.getIntitule()));
                actionsTable.addCell(cell(nullSafe(a.getResponsable() != null ? a.getResponsable().getNomComplet() : null)));
                actionsTable.addCell(cell(a.getEcheance() != null ? a.getEcheance().format(DATE_FORMAT) : "-"));
                actionsTable.addCell(cell(a.getEtatExecution().name()));
            }
            if (actions.isEmpty()) {
                PdfPCell empty = new PdfPCell(new com.lowagie.text.Phrase("Aucune action enregistrée", TEXT_FONT));
                empty.setColspan(4);
                actionsTable.addCell(empty);
            }
            document.add(actionsTable);

            document.close();
            return out.toByteArray();
        } catch (DocumentException ex) {
            throw new IllegalStateException("Échec de la génération du PDF", ex);
        }
    }

    public byte[] exportEtatGlobal(List<Reforme> reformes) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4.rotate(), 24, 24, 54, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            document.add(new Paragraph("État global des réformes — CTSP-RFP", TITLE_FONT));
            document.add(blankLine());

            PdfPTable table = new PdfPTable(7);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{2.5f, 1.3f, 1.3f, 1.5f, 1.2f, 1f, 1f});
            addHeaderCell(table, "Intitulé");
            addHeaderCell(table, "Axe stratégique");
            addHeaderCell(table, "Pôle");
            addHeaderCell(table, "Responsable");
            addHeaderCell(table, "Statut");
            addHeaderCell(table, "Avancement");
            addHeaderCell(table, "Fin prévue");
            for (Reforme r : reformes) {
                table.addCell(cell(r.getIntitule()));
                table.addCell(cell(nullSafe(r.getAxeStrategique() != null ? r.getAxeStrategique().getNom() : null)));
                table.addCell(cell(r.getPole().getNom()));
                table.addCell(cell(nullSafe(r.getResponsable() != null ? r.getResponsable().getNomComplet() : null)));
                table.addCell(cell(r.getStatut().name()));
                table.addCell(cell(r.getNiveauAvancement() + " %"));
                table.addCell(cell(r.getDateFinPrevue() != null ? r.getDateFinPrevue().format(DATE_FORMAT) : "-"));
            }
            document.add(table);

            document.close();
            return out.toByteArray();
        } catch (DocumentException ex) {
            throw new IllegalStateException("Échec de la génération du PDF", ex);
        }
    }

    private void addRow(PdfPTable table, String label, String value) {
        PdfPCell labelCell = new PdfPCell(new com.lowagie.text.Phrase(label, LABEL_FONT));
        labelCell.setBorder(0);
        PdfPCell valueCell = new PdfPCell(new com.lowagie.text.Phrase(value, TEXT_FONT));
        valueCell.setBorder(0);
        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private void addHeaderCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new com.lowagie.text.Phrase(text, HEADER_FONT));
        cell.setGrayFill(0.85f);
        table.addCell(cell);
    }

    private PdfPCell cell(String text) {
        return new PdfPCell(new com.lowagie.text.Phrase(text, TEXT_FONT));
    }

    private String nullSafe(String value) {
        return value != null && !value.isBlank() ? value : "-";
    }

    private Paragraph blankLine() {
        return new Paragraph(" ");
    }
}
