package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.service.IEquipementService;
import tn.esprit.autoloc.web.dto.EquipementDTO;
import tn.esprit.autoloc.web.mapper.EquipementMapper;

import java.util.List;

@Tag(name = "Équipements", description = "Gestion des équipements")
@RestController
@RequestMapping("/equipements")
@RequiredArgsConstructor
public class EquipementController {

    private final IEquipementService equipementService;
    private final EquipementMapper equipementMapper;

    @Operation(summary = "Lister les équipements",
            description = "Retourne la liste complète des équipements")
    @ApiResponse(responseCode = "200", description = "Liste retournée")
    @GetMapping
    public List<EquipementDTO> findAll() {
        return equipementMapper.toDtoList(equipementService.findAll());
    }

    @Operation(summary = "Consulter un équipement",
            description = "Retourne un équipement à partir de son identifiant")
    @ApiResponse(responseCode = "200", description = "Équipement trouvé")
    @ApiResponse(responseCode = "404", description = "Équipement introuvable")
    @GetMapping("/{id}")
    public EquipementDTO findById(
            @Parameter(description = "Identifiant de l'équipement") @PathVariable Long id) {
        return equipementMapper.toDto(equipementService.findById(id));
    }

    @Operation(summary = "Ajouter un équipement",
            description = "Crée un équipement. L'identifiant doit être vide, il est généré automatiquement")
    @ApiResponse(responseCode = "201", description = "Équipement créé")
    @ApiResponse(responseCode = "400", description = "Données invalides ou identifiant déjà renseigné")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipementDTO create(@Valid @RequestBody EquipementDTO equipementDTO) {
        Equipement equipement = equipementMapper.toEntity(equipementDTO);
        return equipementMapper.toDto(equipementService.create(equipement));
    }

    @Operation(summary = "Modifier un équipement",
            description = "Met à jour tous les champs d'un équipement existant")
    @ApiResponse(responseCode = "200", description = "Équipement modifié")
    @ApiResponse(responseCode = "404", description = "Équipement introuvable")
    @PutMapping("/{id}")
    public EquipementDTO update(
            @Parameter(description = "Identifiant de l'équipement à modifier") @PathVariable Long id,
            @Valid @RequestBody EquipementDTO equipementDTO) {
        Equipement equipement = equipementMapper.toEntity(equipementDTO);
        return equipementMapper.toDto(equipementService.update(id, equipement));
    }

    @Operation(summary = "Supprimer un équipement",
            description = "Supprime un équipement à partir de son identifiant")
    @ApiResponse(responseCode = "204", description = "Équipement supprimé")
    @ApiResponse(responseCode = "404", description = "Équipement introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @Parameter(description = "Identifiant de l'équipement à supprimer") @PathVariable Long id) {
        equipementService.deleteById(id);
    }
}
