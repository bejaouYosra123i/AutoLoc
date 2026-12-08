package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.repository.IPaiementRepository;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.mapper.ContratMapper;

import java.util.List;

@Tag(name = "Contrats", description = "Gestion des contrats de location")
@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final IContratService contratService;
    private final IPaiementRepository paiementRepository;
    private final ContratMapper contratMapper;

    @Operation(summary = "Lister les contrats",
            description = "Retourne la liste complète des contrats de location")
    @ApiResponse(responseCode = "200", description = "Liste retournée")
    @GetMapping
    public List<ContratDTO> findAll() {
        return contratMapper.toDtoList(contratService.findAll());
    }

    @Operation(summary = "Consulter un contrat",
            description = "Retourne un contrat à partir de son identifiant")
    @ApiResponse(responseCode = "200", description = "Contrat trouvé")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    @GetMapping("/{id}")
    public ContratDTO findById(
            @Parameter(description = "Identifiant du contrat") @PathVariable Long id) {
        return contratMapper.toDto(contratService.findById(id));
    }

    @Operation(summary = "Ajouter un contrat",
            description = "Crée un contrat. L'identifiant doit être vide, il est généré automatiquement")
    @ApiResponse(responseCode = "201", description = "Contrat créé")
    @ApiResponse(responseCode = "400", description = "Données invalides ou identifiant déjà renseigné")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDTO create(@Valid @RequestBody ContratDTO contratDTO) {
        Contrat contrat = contratMapper.toEntity(contratDTO);
        return contratMapper.toDto(contratService.create(contrat));
    }

    @Operation(summary = "Modifier un contrat",
            description = "Met à jour tous les champs d'un contrat existant")
    @ApiResponse(responseCode = "200", description = "Contrat modifié")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    @PutMapping("/{id}")
    public ContratDTO update(
            @Parameter(description = "Identifiant du contrat à modifier") @PathVariable Long id,
            @Valid @RequestBody ContratDTO contratDTO) {
        Contrat contrat = contratMapper.toEntity(contratDTO);
        return contratMapper.toDto(contratService.update(id, contrat));
    }

    @Operation(summary = "Supprimer un contrat",
            description = "Détache les paiements du contrat puis supprime le contrat")
    @ApiResponse(responseCode = "204", description = "Contrat supprimé")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @Parameter(description = "Identifiant du contrat à supprimer") @PathVariable Long id) {
        Contrat contrat = contratService.findById(id);

        if (contrat.getPaiements() != null) {
            for (Paiement p : contrat.getPaiements()) {
                p.setContrat(null);
                paiementRepository.save(p);
            }
        }

        contratService.deleteById(id);
    }

    @Operation(summary = "Lister les contrats de l'année en cours",
            description = "Retourne les contrats dont la date de signature est dans l'année en cours")
    @GetMapping("/annee-en-cours")
    public List<ContratDTO> getContratsAnneeEnCours() {
        return contratMapper.toDtoList(contratService.getContratsAnneeEnCours());
    }
}
