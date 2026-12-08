package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;

import java.util.List;

public interface IVehiculeService extends IGenericService<Vehicule, Long> {

     double  calculTarif(Vehicule vehicule, int nbjours, VehiculeOffre offre);
     Vehicule desaffecte(long id);
    Vehicule desaffecte(long id,long idAgence);
    Equipement affecteEquipement(long idVehicule, long idEquipement);
    List<Vehicule> rechercherParTarifMin(double tarif);
    Vehicule getByImmatriculation(String immatriculation);
    List<Vehicule> rechercherParEffectifAgenceMin(int effectifMin);
    List<String> getAllMarques();
    List<Vehicule> rechercherTarifSuperieurMoyenne();
    Vehicule ajouterVehiculeParDefaut();

}
