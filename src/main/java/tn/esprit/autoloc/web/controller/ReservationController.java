package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.ReservationDTO;
import tn.esprit.autoloc.web.mapper.ReservationMapper;

import java.util.List;

@Tag(name = "Réservations", description = "Gestion des réservations de véhicules")
@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final IReservationService reservationService;
    private final IVehiculeService vehiculeService;
    private final IClientService clientService;
    private final IContratService contratService;
    private final ReservationMapper reservationMapper;

    @Operation(summary = "Lister les réservations",
            description = "Retourne la liste complète des réservations")
    @ApiResponse(responseCode = "200", description = "Liste retournée")
    @GetMapping
    public List<ReservationDTO> findAll() {
        return reservationMapper.toDtoList(reservationService.findAll());
    }

    @Operation(summary = "Consulter une réservation",
            description = "Retourne une réservation à partir de son identifiant")
    @ApiResponse(responseCode = "200", description = "Réservation trouvée")
    @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    @GetMapping("/{id}")
    public ReservationDTO findById(
            @Parameter(description = "Identifiant de la réservation") @PathVariable Long id) {
        return reservationMapper.toDto(reservationService.findById(id));
    }

    @Operation(summary = "Ajouter une réservation",
            description = "Crée une réservation. L'identifiant doit être vide, il est généré automatiquement")
    @ApiResponse(responseCode = "201", description = "Réservation créée")
    @ApiResponse(responseCode = "400", description = "Données invalides ou identifiant déjà renseigné")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationDTO create(@Valid @RequestBody ReservationDTO reservationDTO) {
        Reservation reservation = reservationMapper.toEntity(reservationDTO);

        Vehicule vehicule = vehiculeService.findById(reservationDTO.getVehiculeId());
        reservation.setVehicule(vehicule);

        Client client = clientService.findById(reservationDTO.getClientId());
        reservation.setClient(client);

        if (reservationDTO.getContratId() != null) {
            Contrat contrat = contratService.findById(reservationDTO.getContratId());
            reservation.setContrat(contrat);
        }

        return reservationMapper.toDto(reservationService.create(reservation));
    }

    @Operation(summary = "Modifier une réservation",
            description = "Met à jour tous les champs d'une réservation existante")
    @ApiResponse(responseCode = "200", description = "Réservation modifiée")
    @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    @PutMapping("/{id}")
    public ReservationDTO update(
            @Parameter(description = "Identifiant de la réservation à modifier") @PathVariable Long id,
            @Valid @RequestBody ReservationDTO reservationDTO) {
        Reservation reservation = reservationMapper.toEntity(reservationDTO);

        Vehicule vehicule = vehiculeService.findById(reservationDTO.getVehiculeId());
        reservation.setVehicule(vehicule);

        Client client = clientService.findById(reservationDTO.getClientId());
        reservation.setClient(client);

        if (reservationDTO.getContratId() != null) {
            Contrat contrat = contratService.findById(reservationDTO.getContratId());
            reservation.setContrat(contrat);
        }

        return reservationMapper.toDto(reservationService.update(id, reservation));
    }

    @Operation(summary = "Supprimer une réservation",
            description = "Supprime une réservation à partir de son identifiant")
    @ApiResponse(responseCode = "204", description = "Réservation supprimée")
    @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @Parameter(description = "Identifiant de la réservation à supprimer") @PathVariable Long id) {
        reservationService.deleteById(id);
    }
}
