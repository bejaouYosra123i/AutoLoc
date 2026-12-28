package tn.esprit.autoloc.service;

import tn.esprit.autoloc.DTO.AgenceVehiculeCount;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;

import java.util.List;

public interface IAgenceService extends IGenericService<Agence, Long> {

    boolean hasVehicules(Long id);
    String simuler(Agence agence, int nbJours, VehiculeOffre offre);
    Agence updateAvecEmployes(Long id, Agence agence);
    Agence findByNom(String nom);
    List<Agence> findByAdresseContainingIgnoreCase(String adresse);
    List<AgenceVehiculeCount> getAgencesWithVehiculeCount();
    void checkEffectif();
}