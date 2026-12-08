package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Vehicule;

import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
    List<Vehicule> findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(double tarif);

    // Q10
    @Query("SELECT v FROM Vehicule v WHERE v.immatriculation = :immatriculation")
    Optional<Vehicule> findByImmatriculationJpql(@Param("immatriculation") String immatriculation);

    // Q11
    @Query("SELECT v FROM Vehicule v WHERE v.agence.effectif >= :effectifMin")
    List<Vehicule> findByAgenceEffectifGreaterThanEqual(@Param("effectifMin") int effectifMin);

    // Q12
    @Query("SELECT DISTINCT v.marque FROM Vehicule v")
    List<String> findAllMarques();

    // Q13
    @Query("SELECT v FROM Vehicule v WHERE v.tarifJournalier > (SELECT AVG(v2.tarifJournalier) FROM Vehicule v2) ORDER BY v.tarifJournalier DESC")
    List<Vehicule> findVehiculesTarifSuperieurMoyenne();
}
