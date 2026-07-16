package com.ctsprfp.backend.referentiels;

import com.ctsprfp.backend.audit.AuditService;
import com.ctsprfp.backend.common.BadRequestException;
import com.ctsprfp.backend.common.ResourceNotFoundException;
import com.ctsprfp.backend.referentiels.dto.AxeStrategiqueDto;
import com.ctsprfp.backend.referentiels.dto.StructurePorteuseDto;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ReferentielController {

    private final AxeStrategiqueRepository axeRepository;
    private final StructurePorteuseRepository structureRepository;
    private final AuditService auditService;

    @GetMapping("/api/axes-strategiques")
    public List<AxeStrategiqueDto.Response> listAxes() {
        return axeRepository.findAll().stream().map(AxeStrategiqueDto.Response::from).toList();
    }

    @PostMapping("/api/axes-strategiques")
    @PreAuthorize("hasRole('ADMIN')")
    public AxeStrategiqueDto.Response createAxe(@Valid @RequestBody AxeStrategiqueDto.Request request) {
        if (axeRepository.existsByNomIgnoreCase(request.nom())) {
            throw new BadRequestException("Un axe stratégique avec ce nom existe déjà");
        }
        AxeStrategique axe = AxeStrategique.builder().nom(request.nom()).description(request.description()).build();
        axe = axeRepository.save(axe);
        auditService.log("CREATE_AXE", "AxeStrategique", axe.getId(), axe.getNom());
        return AxeStrategiqueDto.Response.from(axe);
    }

    @PutMapping("/api/axes-strategiques/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public AxeStrategiqueDto.Response updateAxe(@PathVariable Long id, @Valid @RequestBody AxeStrategiqueDto.Request request) {
        AxeStrategique axe = axeRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Axe stratégique", id));
        axe.setNom(request.nom());
        axe.setDescription(request.description());
        auditService.log("UPDATE_AXE", "AxeStrategique", axe.getId(), axe.getNom());
        return AxeStrategiqueDto.Response.from(axe);
    }

    @GetMapping("/api/structures-porteuses")
    public List<StructurePorteuseDto.Response> listStructures() {
        return structureRepository.findAll().stream().map(StructurePorteuseDto.Response::from).toList();
    }

    @PostMapping("/api/structures-porteuses")
    @PreAuthorize("hasRole('ADMIN')")
    public StructurePorteuseDto.Response createStructure(@Valid @RequestBody StructurePorteuseDto.Request request) {
        StructurePorteuse structure = StructurePorteuse.builder().nom(request.nom()).sigle(request.sigle()).build();
        structure = structureRepository.save(structure);
        auditService.log("CREATE_STRUCTURE", "StructurePorteuse", structure.getId(), structure.getNom());
        return StructurePorteuseDto.Response.from(structure);
    }

    @PutMapping("/api/structures-porteuses/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public StructurePorteuseDto.Response updateStructure(@PathVariable Long id, @Valid @RequestBody StructurePorteuseDto.Request request) {
        StructurePorteuse structure = structureRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Structure porteuse", id));
        structure.setNom(request.nom());
        structure.setSigle(request.sigle());
        auditService.log("UPDATE_STRUCTURE", "StructurePorteuse", structure.getId(), structure.getNom());
        return StructurePorteuseDto.Response.from(structure);
    }
}
