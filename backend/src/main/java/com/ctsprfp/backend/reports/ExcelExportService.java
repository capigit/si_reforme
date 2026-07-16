package com.ctsprfp.backend.reports;

import com.ctsprfp.backend.reformes.Reforme;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class ExcelExportService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String[] HEADERS = {
            "Intitulé", "Axe stratégique", "Pôle", "Structure porteuse", "Responsable",
            "Date début", "Date fin prévue", "Date fin réelle", "Statut", "Avancement (%)"
    };

    public byte[] exportReformes(List<Reforme> reformes) {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Réformes");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            Row header = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(HEADERS[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIndex = 1;
            for (Reforme r : reformes) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(r.getIntitule());
                row.createCell(1).setCellValue(r.getAxeStrategique() != null ? r.getAxeStrategique().getNom() : "");
                row.createCell(2).setCellValue(r.getPole().getNom());
                row.createCell(3).setCellValue(r.getStructurePorteuse() != null ? r.getStructurePorteuse().getNom() : "");
                row.createCell(4).setCellValue(r.getResponsable() != null ? r.getResponsable().getNomComplet() : "");
                row.createCell(5).setCellValue(r.getDateDebut() != null ? r.getDateDebut().format(DATE_FORMAT) : "");
                row.createCell(6).setCellValue(r.getDateFinPrevue() != null ? r.getDateFinPrevue().format(DATE_FORMAT) : "");
                row.createCell(7).setCellValue(r.getDateFinReelle() != null ? r.getDateFinReelle().format(DATE_FORMAT) : "");
                row.createCell(8).setCellValue(r.getStatut().name());
                row.createCell(9).setCellValue(r.getNiveauAvancement());
            }

            for (int i = 0; i < HEADERS.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new UncheckedIOException("Échec de la génération du fichier Excel", ex);
        }
    }
}
