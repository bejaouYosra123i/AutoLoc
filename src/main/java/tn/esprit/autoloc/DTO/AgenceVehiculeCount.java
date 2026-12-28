package tn.esprit.autoloc.DTO;

public record AgenceVehiculeCount(String agence, Long nbVehicules, int effectif, Long nbEmployes) {
    public AgenceVehiculeCount(String agence, Long nbVehicules) {
        this(agence, nbVehicules, 0, 0L);
    }

    public AgenceVehiculeCount(String agence, int effectif, Long nbEmployes) {
        this(agence, 0L, effectif, nbEmployes);
    }
}