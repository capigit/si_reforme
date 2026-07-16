package com.ctsprfp.backend.users;

import com.ctsprfp.backend.audit.AuditService;
import com.ctsprfp.backend.common.BadRequestException;
import com.ctsprfp.backend.common.ResourceNotFoundException;
import com.ctsprfp.backend.users.dto.PoleRequest;
import com.ctsprfp.backend.users.dto.PoleResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PoleService {

    private final PoleRepository poleRepository;
    private final AuditService auditService;

    public List<PoleResponse> list() {
        return poleRepository.findAll().stream().map(PoleResponse::from).toList();
    }

    @Transactional
    public PoleResponse create(PoleRequest request) {
        if (poleRepository.existsByNomIgnoreCase(request.nom())) {
            throw new BadRequestException("Un pôle avec ce nom existe déjà");
        }
        Pole pole = Pole.builder().nom(request.nom()).description(request.description()).build();
        pole = poleRepository.save(pole);
        auditService.log("CREATE_POLE", "Pole", pole.getId(), pole.getNom());
        return PoleResponse.from(pole);
    }

    @Transactional
    public PoleResponse update(Long id, PoleRequest request) {
        Pole pole = poleRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Pôle", id));
        pole.setNom(request.nom());
        pole.setDescription(request.description());
        auditService.log("UPDATE_POLE", "Pole", pole.getId(), pole.getNom());
        return PoleResponse.from(pole);
    }
}
