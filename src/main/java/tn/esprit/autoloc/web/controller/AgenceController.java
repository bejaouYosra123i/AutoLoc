package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.DTO.AgenceVehiculeCount;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IAgenceSimulationService;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.mapper.AgenceMapper;

import java.util.List;

@Tag(name = "Agences", description = "Gestion des agences de location")
@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
public class AgenceController {

    private final IAgenceService agenceService;
    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceSimulationService simulationService;
    private final AgenceMapper agenceMapper;

    @Operation(summary = "Lister les agences",
            description = "Retourne la liste complète des agences")
    @ApiResponse(responseCode = "200", description = "Liste retournée")
    @GetMapping
    public List<AgenceDTO> findAll() {
        return agenceMapper.toDtoList(agenceService.findAll());
    }

    @Operation(summary = "Consulter une agence",
            description = "Retourne une agence à partir de son identifiant")
    @ApiResponse(responseCode = "200", description = "Agence trouvée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @GetMapping("/{id}")
    public AgenceDTO findById(
            @Parameter(description = "Identifiant de l'agence") @PathVariable Long id) {
        return agenceMapper.toDto(agenceService.findById(id));
    }

    @Operation(summary = "Ajouter une agence",
            description = "Crée une agence. L'identifiant doit être vide, il est généré automatiquement")
    @ApiResponse(responseCode = "201", description = "Agence créée")
    @ApiResponse(responseCode = "400", description = "Données invalides ou identifiant déjà renseigné")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenceDTO create(@Valid @RequestBody AgenceDTO agenceDTO) {
        Agence agence = agenceMapper.toEntity(agenceDTO);
        return agenceMapper.toDto(agenceService.create(agence));
    }

    @Operation(summary = "Modifier une agence",
            description = "Met à jour tous les champs d'une agence existante")
    @ApiResponse(responseCode = "200", description = "Agence modifiée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @PutMapping("/{id}")
    public AgenceDTO update(
            @Parameter(description = "Identifiant de l'agence à modifier") @PathVariable Long id,
            @Valid @RequestBody AgenceDTO agenceDTO) {
        Agence agence = agenceMapper.toEntity(agenceDTO);
        return agenceMapper.toDto(agenceService.update(id, agence));
    }

    @Operation(summary = "Supprimer une agence",
            description = "Détache les véhicules de l'agence puis supprime l'agence")
    @ApiResponse(responseCode = "204", description = "Agence supprimée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @Parameter(description = "Identifiant de l'agence à supprimer") @PathVariable Long id) {
        Agence agence = agenceService.findById(id);

        if (agence.getVehicules() != null) {
            for (Vehicule v : agence.getVehicules()) {
                v.setAgence(null);
                vehiculeRepository.save(v);
            }
        }

        agenceService.deleteById(id);
    }

    @GetMapping("/{id}/simuler")
    public String simuler(@PathVariable Long id,
                          @RequestParam int jours,
                          @RequestParam VehiculeOffre offre) {
        Agence agence = agenceService.findById(id);
        return simulationService.simuler(agence, jours, offre);
    }

    @PutMapping("/{id}/employes")
    public AgenceDTO updateAvecEmployes(@PathVariable Long id, @Valid @RequestBody AgenceDTO agenceDTO) {
        Agence agence = agenceMapper.toEntity(agenceDTO);
        return agenceMapper.toDto(agenceService.updateAvecEmployes(id, agence));
    }
    @PostMapping("/findByNom")
    public AgenceDTO createByNom( @RequestParam String nom) {

        return agenceMapper.toDto(agenceService.findByNom(nom));
    }
    @GetMapping("/recherche-adresse")
    public List<AgenceDTO> findByAdresse(@RequestParam String adresse) {
        return agenceMapper.toDtoList(agenceService.findByAdresseContainingIgnoreCase(adresse));
    }

    @Operation(summary = "Lister les agences avec leur nombre de véhicules",
            description = "Retourne la liste des agences avec le nombre de véhicules associés")
    @GetMapping("/vehicules-count")
    public List<AgenceVehiculeCount> getAgencesWithVehiculeCount() {
        return agenceService.getAgencesWithVehiculeCount();
    }
}
