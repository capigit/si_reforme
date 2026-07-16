package com.ctsprfp.backend.documents;

import com.ctsprfp.backend.documents.dto.DocumentResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class DocumentController {

    private final DocumentService documentService;

    @GetMapping("/api/reformes/{reformeId}/documents")
    public List<DocumentResponse> list(@PathVariable Long reformeId) {
        return documentService.listByReforme(reformeId);
    }

    @PostMapping(value = "/api/reformes/{reformeId}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_POLE','ASSISTANT_TECHNIQUE')")
    public DocumentResponse upload(
            @PathVariable Long reformeId,
            @RequestParam(required = false) Long actionId,
            @RequestParam("fichier") MultipartFile fichier
    ) {
        return documentService.upload(reformeId, actionId, fichier);
    }

    @GetMapping("/api/documents/{id}/download")
    public ResponseEntity<org.springframework.core.io.Resource> download(@PathVariable Long id) {
        DocumentService.LoadedFile loaded = documentService.download(id);
        String encodedName = URLEncoder.encode(loaded.document().getNomFichier(), StandardCharsets.UTF_8);
        String contentType = loaded.document().getTypeMime() != null
                ? loaded.document().getTypeMime()
                : MediaType.APPLICATION_OCTET_STREAM_VALUE;
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedName)
                .body(loaded.resource());
    }
}
