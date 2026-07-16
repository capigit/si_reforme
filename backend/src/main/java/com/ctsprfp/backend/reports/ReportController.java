package com.ctsprfp.backend.reports;

import com.ctsprfp.backend.actions.Action;
import com.ctsprfp.backend.actions.ActionRepository;
import com.ctsprfp.backend.reformes.Reforme;
import com.ctsprfp.backend.reformes.ReformeService;
import com.ctsprfp.backend.reformes.StatutReforme;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Transactional(readOnly = true)
public class ReportController {

    private static final MediaType XLSX = MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ReformeService reformeService;
    private final ActionRepository actionRepository;
    private final ExcelExportService excelExportService;
    private final PdfExportService pdfExportService;

    @GetMapping("/reformes/export/excel")
    public ResponseEntity<byte[]> exportExcel(
            @RequestParam(required = false) Long poleId,
            @RequestParam(required = false) StatutReforme statut,
            @RequestParam(required = false) Long axeId
    ) {
        List<Reforme> reformes = reformeService.listEntitiesForExport(poleId, statut, axeId);
        byte[] content = excelExportService.exportReformes(reformes);
        return fileResponse(content, XLSX, "reformes_" + LocalDate.now() + ".xlsx");
    }

    @GetMapping("/reformes/{id}/export/pdf")
    public ResponseEntity<byte[]> exportSynthesePdf(@PathVariable Long id) {
        Reforme reforme = reformeService.getEntityChecked(id);
        List<Action> actions = actionRepository.findByReformeIdOrderByEcheanceAsc(id);
        byte[] content = pdfExportService.exportSynthese(reforme, actions);
        return fileResponse(content, MediaType.APPLICATION_PDF, "synthese_reforme_" + id + ".pdf");
    }

    @GetMapping("/reformes/export/pdf/global")
    public ResponseEntity<byte[]> exportGlobalPdf(
            @RequestParam(required = false) Long poleId,
            @RequestParam(required = false) StatutReforme statut,
            @RequestParam(required = false) Long axeId
    ) {
        List<Reforme> reformes = reformeService.listEntitiesForExport(poleId, statut, axeId);
        byte[] content = pdfExportService.exportEtatGlobal(reformes);
        return fileResponse(content, MediaType.APPLICATION_PDF, "etat_global_reformes_" + LocalDate.now() + ".pdf");
    }

    private ResponseEntity<byte[]> fileResponse(byte[] content, MediaType mediaType, String filename) {
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(filename).build().toString())
                .body(content);
    }
}
