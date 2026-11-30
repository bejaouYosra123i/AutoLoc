package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IEmployeService;
import tn.esprit.autoloc.web.dto.EmployeDTO;
import tn.esprit.autoloc.web.mapper.EmployeMapper;

import java.util.List;

@Tag(name = "Employés", description = "Gestion des employés")
@RestController
@RequestMapping("/employes")
@RequiredArgsConstructor
public class EmployeController {

    private final IEmployeService employeService;
    private final IAgenceService agenceService;
    private final EmployeMapper employeMapper;

    @Operation(summary = "Lister les employés",
            description = "Retourne la liste complète des employés")
    @ApiResponse(responseCode = "200", description = "Liste retournée")
    @GetMapping
    public List<EmployeDTO> findAll() {
        return employeMapper.toDtoList(employeService.findAll());
    }

    @Operation(summary = "Consulter un employé",
            description = "Retourne un employé à partir de son identifiant")
    @ApiResponse(responseCode = "200", description = "Employé trouvé")
    @ApiResponse(responseCode = "404", description = "Employé introuvable")
    @GetMapping("/{id}")
    public EmployeDTO findById(
            @Parameter(description = "Identifiant de l'employé") @PathVariable Long id) {
        return employeMapper.toDto(employeService.findById(id));
    }

    @Operation(summary = "Ajouter un employé",
            description = "Crée un employé. L'identifiant doit être vide, il est généré automatiquement")
    @ApiResponse(responseCode = "201", description = "Employé créé")
    @ApiResponse(responseCode = "400", description = "Données invalides ou identifiant déjà renseigné")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeDTO create(@Valid @RequestBody EmployeDTO employeDTO) {
        Employe employe = employeMapper.toEntity(employeDTO);
        if (employeDTO.getAgenceId() != null) {
            employe.setAgence(agenceService.findById(employeDTO.getAgenceId()));
        }
        return employeMapper.toDto(employeService.create(employe));
    }

    @Operation(summary = "Modifier un employé",
            description = "Met à jour tous les champs d'un employé existant")
    @ApiResponse(responseCode = "200", description = "Employé modifié")
    @ApiResponse(responseCode = "404", description = "Employé introuvable")
    @PutMapping("/{id}")
    public EmployeDTO update(
            @Parameter(description = "Identifiant de l'employé à modifier") @PathVariable Long id,
            @Valid @RequestBody EmployeDTO employeDTO) {
        Employe employe = employeMapper.toEntity(employeDTO);
        if (employeDTO.getAgenceId() != null) {
            employe.setAgence(agenceService.findById(employeDTO.getAgenceId()));
        }
        return employeMapper.toDto(employeService.update(id, employe));
    }

    @Operation(summary = "Supprimer un employé",
            description = "Supprime un employé à partir de son identifiant")
    @ApiResponse(responseCode = "204", description = "Employé supprimé")
    @ApiResponse(responseCode = "404", description = "Employé introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @Parameter(description = "Identifiant de l'employé à supprimer") @PathVariable Long id) {
        employeService.deleteById(id);
    }
}
