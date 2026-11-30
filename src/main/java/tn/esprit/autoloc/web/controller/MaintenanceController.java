package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.service.IMaintenanceService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.MaintenanceDTO;
import tn.esprit.autoloc.web.mapper.MaintenanceMapper;

import java.util.List;

@Tag(name = "Maintenances", description = "Gestion des maintenances de véhicules")
@RestController
@RequestMapping("/maintenances")
@RequiredArgsConstructor
public class MaintenanceController {

    private final IMaintenanceService maintenanceService;
    private final IVehiculeService vehiculeService;
    private final MaintenanceMapper maintenanceMapper;

    @Operation(summary = "Lister les maintenances",
            description = "Retourne la liste complète des maintenances de véhicules")
    @ApiResponse(responseCode = "200", description = "Liste retournée")
    @GetMapping
    public List<MaintenanceDTO> findAll() {
        return maintenanceMapper.toDtoList(maintenanceService.findAll());
    }

    @Operation(summary = "Consulter une maintenance",
            description = "Retourne une maintenance à partir de son identifiant")
    @ApiResponse(responseCode = "200", description = "Maintenance trouvée")
    @ApiResponse(responseCode = "404", description = "Maintenance introuvable")
    @GetMapping("/{id}")
    public MaintenanceDTO findById(
            @Parameter(description = "Identifiant de la maintenance") @PathVariable Long id) {
        return maintenanceMapper.toDto(maintenanceService.findById(id));
    }

    @Operation(summary = "Ajouter une maintenance",
            description = "Crée une maintenance. L'identifiant doit être vide, il est généré automatiquement")
    @ApiResponse(responseCode = "201", description = "Maintenance créée")
    @ApiResponse(responseCode = "400", description = "Données invalides ou identifiant déjà renseigné")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MaintenanceDTO create(@Valid @RequestBody MaintenanceDTO maintenanceDTO) {
        Maintenance maintenance = maintenanceMapper.toEntity(maintenanceDTO);
        if (maintenanceDTO.getVehiculeId() != null) {
            maintenance.setVehicule(vehiculeService.findById(maintenanceDTO.getVehiculeId()));
        }
        return maintenanceMapper.toDto(maintenanceService.create(maintenance));
    }

    @Operation(summary = "Modifier une maintenance",
            description = "Met à jour tous les champs d'une maintenance existante")
    @ApiResponse(responseCode = "200", description = "Maintenance modifiée")
    @ApiResponse(responseCode = "404", description = "Maintenance introuvable")
    @PutMapping("/{id}")
    public MaintenanceDTO update(
            @Parameter(description = "Identifiant de la maintenance à modifier") @PathVariable Long id,
            @Valid @RequestBody MaintenanceDTO maintenanceDTO) {
        Maintenance maintenance = maintenanceMapper.toEntity(maintenanceDTO);
        if (maintenanceDTO.getVehiculeId() != null) {
            maintenance.setVehicule(vehiculeService.findById(maintenanceDTO.getVehiculeId()));
        }
        return maintenanceMapper.toDto(maintenanceService.update(id, maintenance));
    }

    @Operation(summary = "Supprimer une maintenance",
            description = "Supprime une maintenance à partir de son identifiant")
    @ApiResponse(responseCode = "204", description = "Maintenance supprimée")
    @ApiResponse(responseCode = "404", description = "Maintenance introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @Parameter(description = "Identifiant de la maintenance à supprimer") @PathVariable Long id) {
        maintenanceService.deleteById(id);
    }
}
