package com.ctsprfp.backend.documents;

import com.ctsprfp.backend.actions.Action;
import com.ctsprfp.backend.actions.ActionRepository;
import com.ctsprfp.backend.audit.AuditService;
import com.ctsprfp.backend.common.BadRequestException;
import com.ctsprfp.backend.common.ResourceNotFoundException;
import com.ctsprfp.backend.documents.dto.DocumentResponse;
import com.ctsprfp.backend.reformes.Reforme;
import com.ctsprfp.backend.reformes.ReformeRepository;
import com.ctsprfp.backend.security.SecurityUtils;
import com.ctsprfp.backend.users.Role;
import com.ctsprfp.backend.users.User;
import com.ctsprfp.backend.users.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final ReformeRepository reformeRepository;
    private final ActionRepository actionRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final AuditService auditService;

    public List<DocumentResponse> listByReforme(Long reformeId) {
        Reforme reforme = findReforme(reformeId);
        checkReadAccess(reforme);
        return documentRepository.findByReformeIdOrderByDateUploadDesc(reformeId).stream()
                .map(DocumentResponse::from)
                .toList();
    }

    @Transactional
    public DocumentResponse upload(Long reformeId, Long actionId, MultipartFile file) {
        Reforme reforme = findReforme(reformeId);
        checkWriteAccess(reforme);
        Action action = null;
        if (actionId != null) {
            action = actionRepository.findById(actionId)
                    .filter(a -> a.getReforme().getId().equals(reformeId))
                    .orElseThrow(() -> ResourceNotFoundException.of("Action", actionId));
        }

        String storageKey = fileStorageService.store(file);
        User uploader = userRepository.findById(SecurityUtils.currentUserId()).orElse(null);

        Document document = Document.builder()
                .nomFichier(file.getOriginalFilename())
                .cheminStockage(storageKey)
                .typeMime(file.getContentType())
                .taille(file.getSize())
                .reforme(reforme)
                .action(action)
                .uploadePar(uploader)
                .build();
        document = documentRepository.save(document);
        auditService.log("UPLOAD_DOCUMENT", "Document", document.getId(), document.getNomFichier());
        return DocumentResponse.from(document);
    }

    public LoadedFile download(Long documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> ResourceNotFoundException.of("Document", documentId));
        if (document.getReforme() != null) {
            checkReadAccess(document.getReforme());
        }
        Resource resource = fileStorageService.load(document.getCheminStockage());
        return new LoadedFile(document, resource);
    }

    private Reforme findReforme(Long id) {
        return reformeRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Réforme", id));
    }

    private void checkReadAccess(Reforme reforme) {
        if (SecurityUtils.hasGlobalAccess() || SecurityUtils.isLecteur()) {
            return;
        }
        Long userPoleId = SecurityUtils.currentUserPoleId();
        if (userPoleId == null || !userPoleId.equals(reforme.getPole().getId())) {
            throw new AccessDeniedException("Accès refusé aux documents de cette réforme");
        }
    }

    private void checkWriteAccess(Reforme reforme) {
        Role role = SecurityUtils.currentUserRole();
        if (role == Role.ADMIN) {
            return;
        }
        if (role == Role.CHEF_POLE || role == Role.ASSISTANT_TECHNIQUE) {
            Long userPoleId = SecurityUtils.currentUserPoleId();
            if (userPoleId != null && userPoleId.equals(reforme.getPole().getId())) {
                return;
            }
        }
        throw new AccessDeniedException("Rôle non autorisé à déposer des documents pour cette réforme");
    }

    public record LoadedFile(Document document, Resource resource) {
    }
}
