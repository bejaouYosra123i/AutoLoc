package tn.esprit.autoloc;

import jakarta.transaction.Transactional;
import org.junit.Assert;
import org.junit.Test;
import org.junit.jupiter.api.Disabled;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.service.IAgenceService;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest
@Disabled("Old workshop tests - temporarily disabled")

public class AgenceTests {
    @Autowired
    private AgenceRepositoryMock basicAgenceRepository;
    @Autowired
    private IAgenceRepository fullAgenceRepository;
    @Autowired
    private IAgenceService agenceService;


    private Agence addAgence(CrudRepository<Agence,Long> crudRepository) {
        Agence agence = new Agence();
        agence.setNom("Agence ariana");
        agence.setAdresse("1 Rue Hedi");
        agence.setTelephone("71585874");
        agence.setVille("Tunis");
        int ms=(int)System.currentTimeMillis();

        Vehicule v1 = new Vehicule();
        v1.setImmatriculation("785414TU96-"+ms);
        v1.setMarque("Isuzu");
        v1.setModele("DMax");
        v1.setCategorie(CategorieVehicule.SUV);
        v1.setStatut(StatutVehicule.MAINTENANCE);
        v1.setTarifJournalier(new BigDecimal("100"));
        v1.setAgence(agence);

        Vehicule v2 = new Vehicule();
        v2.setImmatriculation("785414TU95-"+ms);
        v2.setMarque("Toyota");
        v2.setModele("Yaris");
        v2.setCategorie(CategorieVehicule.UTILITAIRE);
        v2.setStatut(StatutVehicule.DISPONIBLE);
        v2.setTarifJournalier(new BigDecimal("80"));
        v2.setAgence(agence);

        Set<Vehicule> vehicules = new HashSet<>();
        vehicules.add(v1);
        vehicules.add(v2);
        agence.setVehicules(vehicules);

        return crudRepository.save(agence);
    }
    @Test
    public void basicAddAgence() {
        Agence saved = addAgence(basicAgenceRepository);
        assertNotNull(saved);
        assertNotNull(saved.getIdAgence());
    }

    @Test
    public void fullAddAgence() {
        Agence saved = addAgence(fullAgenceRepository);
        assertNotNull(saved);
        assertNotNull(saved.getIdAgence());
    }

    private void loadAgence(CrudRepository<Agence, Long> repository, String type) {
        StringBuilder sb = new StringBuilder();
        sb.append("Depot utilise : ").append(type).append("\n");

        for (Agence a : repository.findAll()) {
            sb.append(a.getIdAgence()).append(" | ").append(a.getNom()).append("\n");
            sb.append("Vehicules Count : ").append(a.getVehicules().size()).append("\n");
            for (Vehicule v : a.getVehicules()) {
                sb.append("=== ").append(v.getIdVehicule()).append("|")
                        .append(v.getImmatriculation()).append("\n");
            }
        }
        Assert.fail(sb.toString());
    }

    @Test
    @Transactional
    public void basicLoadAgence() {
        assertNotNull(basicAgenceRepository);
        loadAgence(basicAgenceRepository, "basic");
    }

    @Test
    @Transactional
    public void fullLoadAgence() {
        assertNotNull(fullAgenceRepository);
        loadAgence(fullAgenceRepository, "full");
    }
    @Test
    public void loadSortedAgences() {
        StringBuilder sb = new StringBuilder();

        List<Agence> agences = fullAgenceRepository.findAll(Sort.by(Sort.Direction.DESC, "idAgence"));

        for (Agence a : agences) {
            sb.append(a.getIdAgence()).append(" | ").append(a.getNom()).append("\n");
        }
        assertNotNull(agences);
        Assert.fail(sb.toString());
    }
    @Test
    public void loadPagedAgences() {
        StringBuilder sb = new StringBuilder();

        Pageable pageable = PageRequest.of(1, 2, Sort.by(Sort.Direction.DESC, "idAgence"));
        Page<Agence> page = fullAgenceRepository.findAll(pageable);

        sb.append("Total pages : ").append(page.getTotalPages()).append("\n");

        for (int i = 0; i < page.getTotalPages(); i++) {
            pageable = PageRequest.of(i, 2, Sort.by(Sort.Direction.DESC, "idAgence"));
            page = fullAgenceRepository.findAll(pageable);

            sb.append("--- Page en cours : ").append(page.getNumber()).append("\n");
            for (Agence a : page.getContent()) {
                sb.append(a.getIdAgence()).append(" | ").append(a.getNom()).append("\n");
            }
        }
        assertNotNull(page);
        Assert.fail(sb.toString());
    }
    @Test
    public void createAgence() {
        Agence agence = new Agence();
        agence.setNom("Agence Tunis");
        agence.setAdresse("Avenue Habib Bourguiba, Tunis");
        agence.setTelephone("71000000");
        agence.setVille("Tunis");
        Agence saved = agenceService.create(agence);

        assertNotNull(saved);
        assertNotNull(saved.getIdAgence());
        assertEquals("Agence Tunis", saved.getNom());
    }


}
@Repository
interface  AgenceRepositoryMock  extends CrudRepository<Agence,Long> {

}