package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.EquipementDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.mapper.EquipementMapper;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.util.List;

@Tag(name = "Véhicules", description = "Gestion des véhicules de la flotte")
@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;
    private final IAgenceService agenceService;
    private final IReservationRepository reservationRepository;
    private final VehiculeMapper vehiculeMapper;
    private final EquipementMapper equipementMapper;

    @Operation(summary = "Lister les véhicules",
            description = "Retourne la liste complète des véhicules")
    @ApiResponse(responseCode = "200", description = "Liste retournée")
    @GetMapping
    public List<VehiculeDTO> findAll() {
        return vehiculeMapper.toDtoList(vehiculeService.findAll());
    }

    @Operation(summary = "Consulter un véhicule",
            description = "Retourne un véhicule à partir de son identifiant")
    @ApiResponse(responseCode = "200", description = "Véhicule trouvé")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @GetMapping("/{id}")
    public VehiculeDTO findById(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        return vehiculeMapper.toDto(vehiculeService.findById(id));
    }

    @Operation(summary = "Ajouter un véhicule",
            description = "Crée un véhicule. L'identifiant doit être vide, il est généré automatiquement")
    @ApiResponse(responseCode = "201", description = "Véhicule créé")
    @ApiResponse(responseCode = "400", description = "Données invalides ou identifiant déjà renseigné")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO create(@Valid @RequestBody VehiculeDTO vehiculeDTO) {
        Vehicule vehicule = vehiculeMapper.toEntity(vehiculeDTO);
        if (vehiculeDTO.getAgenceId() != null) {
            vehicule.setAgence(agenceService.findById(vehiculeDTO.getAgenceId()));
        }
        return vehiculeMapper.toDto(vehiculeService.create(vehicule));
    }

    @Operation(summary = "Modifier un véhicule",
            description = "Met à jour tous les champs d'un véhicule existant")
    @ApiResponse(responseCode = "200", description = "Véhicule modifié")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @PutMapping("/{id}")
    public VehiculeDTO update(
            @Parameter(description = "Identifiant du véhicule à modifier") @PathVariable Long id,
            @Valid @RequestBody VehiculeDTO vehiculeDTO) {
        Vehicule vehicule = vehiculeMapper.toEntity(vehiculeDTO);
        if (vehiculeDTO.getAgenceId() != null) {
            vehicule.setAgence(agenceService.findById(vehiculeDTO.getAgenceId()));
        }
        return vehiculeMapper.toDto(vehiculeService.update(id, vehicule));
    }

    @Operation(summary = "Supprimer un véhicule",
            description = "Détache les réservations du véhicule puis supprime le véhicule")
    @ApiResponse(responseCode = "204", description = "Véhicule supprimé")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @Parameter(description = "Identifiant du véhicule à supprimer") @PathVariable Long id) {
        Vehicule vehicule = vehiculeService.findById(id);

        if (vehicule.getReservations() != null) {
            for (Reservation r : vehicule.getReservations()) {
                r.setVehicule(null);
                reservationRepository.save(r);
            }
        }

        vehiculeService.deleteById(id);
    }

    @PutMapping("/desaffecte/{id}")
    public VehiculeDTO desaffecte(@PathVariable Long id) {
        return vehiculeMapper.toDto(vehiculeService.desaffecte(id));
    }

    @PutMapping("/affecte/{id}/{idAgence}")
    public VehiculeDTO affecte(@PathVariable Long id, @PathVariable Long idAgence) {
        return vehiculeMapper.toDto(vehiculeService.desaffecte(id, idAgence));
    }

    @PutMapping("/affecte-equipement/{id}/{idEquipement}")
    public EquipementDTO affecteEquipement(@PathVariable Long id, @PathVariable Long idEquipement) {
        return equipementMapper.toDto(vehiculeService.affecteEquipement(id, idEquipement));
    }
    @GetMapping("/tarif-min")
    public List<Vehicule> rechercherParTarifMin(@RequestParam double tarif) {
        return vehiculeService.rechercherParTarifMin(tarif);
    }

    @Operation(summary = "Rechercher un véhicule par immatriculation",
            description = "Retourne le véhicule correspondant à l'immatriculation donnée")
    @ApiResponse(responseCode = "200", description = "Véhicule trouvé")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @GetMapping("/immatriculation")
    public VehiculeDTO getByImmatriculation(@RequestParam String immatriculation) {
        return vehiculeMapper.toDto(vehiculeService.getByImmatriculation(immatriculation));
    }

    @Operation(summary = "Rechercher les véhicules par effectif minimal d'agence",
            description = "Retourne les véhicules dont l'agence a un effectif supérieur ou égal au nombre donné")
    @GetMapping("/agence-effectif-min")
    public List<VehiculeDTO> rechercherParEffectifAgenceMin(@RequestParam int effectif) {
        return vehiculeMapper.toDtoList(vehiculeService.rechercherParEffectifAgenceMin(effectif));
    }

    @Operation(summary = "Lister les marques de véhicules",
            description = "Retourne la liste des marques distinctes des véhicules")
    @GetMapping("/marques")
    public List<String> getAllMarques() {
        return vehiculeService.getAllMarques();
    }

    @Operation(summary = "Lister les véhicules au tarif supérieur à la moyenne",
            description = "Retourne les véhicules dont le tarif journalier est supérieur à la moyenne, triés par tarif décroissant")
    @GetMapping("/tarif-superieur-moyenne")
    public List<VehiculeDTO> rechercherTarifSuperieurMoyenne() {
        return vehiculeMapper.toDtoList(vehiculeService.rechercherTarifSuperieurMoyenne());
    }

    @Operation(summary = "Ajouter un véhicule par défaut",
            description = "Crée un véhicule avec des valeurs par défaut et la date en cours dans l'immatriculation")
    @ApiResponse(responseCode = "201", description = "Véhicule par défaut créé")
    @PostMapping("/par-defaut")
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO ajouterVehiculeParDefaut() {
        return vehiculeMapper.toDto(vehiculeService.ajouterVehiculeParDefaut());
    }

}
