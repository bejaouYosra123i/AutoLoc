package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.DTO.AgenceVehiculeCount;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;

@Service

@RequiredArgsConstructor
public class BasicAgenceServiceImpl implements IAgenceService {
     private final IAgenceRepository repository;
    @Override
    public boolean check(Agence agence, boolean isNew) {

        return Utils.isNotEmpty(agence.getNom()) &&
                Utils.isNotEmpty(agence.getTelephone());
    }

    @Override
    public Agence create(Agence agence) {
        if (agence.getIdAgence() != null) {
            throw new IllegalArgumentException("identifiant non null !!!!!!!!!");
        }
        if (!check(agence, false)) {
            throw new IllegalArgumentException("Agence invalide");
        }
        return repository.save(agence);
    }

    @Override
    public Agence findById(Long id) {

        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Agence", id.toString()));
    }

    @Override
    public List<Agence> findAll() {
        return List.of();
    }

    @Override
    public Agence update(Long id, Agence agence) {
        Agence existing = findById(id);
        check(agence, false);

        existing.setNom(agence.getNom());
        existing.setAdresse(agence.getAdresse());
        existing.setTelephone(agence.getTelephone());

        return repository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Agence", String.valueOf(id));
        }
        repository.deleteById(id);
    }

    @Override
    public boolean hasVehicules(Long id) {
        return false;
    }

    @Override
    public String simuler(Agence agence, int nbJours, VehiculeOffre offre) {
        return "";
    }

    @Override
    public Agence updateAvecEmployes(Long id, Agence agence) {
        return null;
    }

    @Override
    public Agence findByNom(String nom) {
        return null;
    }

    @Override
    public List<Agence> findByAdresseContainingIgnoreCase(String adresse) {
        return List.of();
    }

    @Override
    public List<AgenceVehiculeCount> getAgencesWithVehiculeCount() {
        return List.of();
    }

    @Override
    public void checkEffectif() {
        // Implémentation basique : aucune vérification effectuée
    }

}










