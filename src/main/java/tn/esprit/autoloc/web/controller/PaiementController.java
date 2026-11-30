package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.service.IPaiementService;
import tn.esprit.autoloc.web.dto.PaiementDTO;
import tn.esprit.autoloc.web.mapper.PaiementMapper;

import java.util.List;

@Tag(name = "Paiements", description = "Consultation des paiements (lecture seule)")
@RestController
@RequestMapping("/paiements")
@RequiredArgsConstructor
public class PaiementController {

    private final IPaiementService paiementService;
    private final PaiementMapper paiementMapper;

    @Operation(summary = "Lister les paiements",
            description = "Retourne la liste complète des paiements enregistrés")
    @ApiResponse(responseCode = "200", description = "Liste retournée")
    @GetMapping
    public List<PaiementDTO> findAll() {
        return paiementMapper.toDtoList(paiementService.findAll());
    }

    @Operation(summary = "Consulter un paiement",
            description = "Retourne un paiement à partir de son identifiant")
    @ApiResponse(responseCode = "200", description = "Paiement trouvé")
    @ApiResponse(responseCode = "404", description = "Paiement introuvable")
    @GetMapping("/{id}")
    public PaiementDTO findById(
            @Parameter(description = "Identifiant du paiement") @PathVariable Long id) {
        return paiementMapper.toDto(paiementService.findById(id));
    }
}
