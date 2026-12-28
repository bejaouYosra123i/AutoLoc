package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.DTO.AgenceVehiculeCount;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.io.AgenceLoggerReporter;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgenceServiceImplTest {

    @Mock
    private IAgenceRepository agenceRepository;

    @Mock
    private IVehiculeService vehiculeService;

    @Mock
    private IEmployeService employeService;

    private AgenceServiceImpl agenceService;
    private Agence validAgence;

    @BeforeEach
    void setUp() {
        agenceService = new AgenceServiceImpl(
                agenceRepository,
                vehiculeService,
                employeService
        );

        validAgence = new Agence();
        validAgence.setNom("Agence Centrale Tunis");
        validAgence.setAdresse("Avenue Habib Bourguiba");
        validAgence.setTelephone("71123456");
        validAgence.setVille("Tunis");
        validAgence.setVehicules(new HashSet<>());
        validAgence.setEmployes(new HashSet<>());
    }

    @Test
    void create_WhenValid_ShouldSaveAndReturn() {
        when(agenceRepository.save(any(Agence.class))).thenAnswer(inv -> {
            Agence a = inv.getArgument(0);
            a.setIdAgence(1L);
            return a;
        });

        Agence result = agenceService.create(validAgence);

        assertNotNull(result);
        assertEquals(1L, result.getIdAgence());
        assertEquals("Agence Centrale Tunis", result.getNom());
        verify(agenceRepository, times(1)).save(validAgence);
    }

    @Test
    void create_WhenIdNotNull_ShouldThrowIllegalArgumentException() {
        validAgence.setIdAgence(10L);

        assertThrows(IllegalArgumentException.class, () -> agenceService.create(validAgence));
        verify(agenceRepository, never()).save(any());
    }

    @Test
    void create_WhenNomIsBlank_ShouldThrowIllegalArgumentException() {
        validAgence.setNom("  ");

        assertThrows(IllegalArgumentException.class, () -> agenceService.create(validAgence));
        verify(agenceRepository, never()).save(any());
    }

    @Test
    void create_WhenTelephoneIsBlank_ShouldThrowIllegalArgumentException() {
        validAgence.setTelephone("");

        assertThrows(IllegalArgumentException.class, () -> agenceService.create(validAgence));
        verify(agenceRepository, never()).save(any());
    }

    @Test
    void create_WhenVilleIsBlank_ShouldThrowIllegalArgumentException() {
        validAgence.setVille(null);

        assertThrows(IllegalArgumentException.class, () -> agenceService.create(validAgence));
        verify(agenceRepository, never()).save(any());
    }

    @Test
    void findById_WhenExists_ShouldReturnAgence() {
        validAgence.setIdAgence(1L);
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(validAgence));

        Agence result = agenceService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getIdAgence());
        verify(agenceRepository, times(1)).findById(1L);
    }

    @Test
    void findById_WhenDoesNotExist_ShouldThrowResourceNotFoundException() {
        when(agenceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> agenceService.findById(99L));
        verify(agenceRepository, times(1)).findById(99L);
    }

    @Test
    void findAll_ShouldReturnList() {
        validAgence.setIdAgence(1L);
        when(agenceRepository.findAll()).thenReturn(List.of(validAgence));

        List<Agence> list = agenceService.findAll();

        assertNotNull(list);
        assertEquals(1, list.size());
        verify(agenceRepository, times(1)).findAll();
    }

    @Test
    void update_WhenValid_ShouldUpdateFieldsAndSave() {
        Agence existing = new Agence();
        existing.setIdAgence(1L);
        existing.setNom("Ancien Nom");
        existing.setAdresse("Ancienne Adresse");
        existing.setTelephone("71000000");
        existing.setVille("Ariana");

        when(agenceRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(agenceRepository.save(any(Agence.class))).thenAnswer(inv -> inv.getArgument(0));

        Agence updated = agenceService.update(1L, validAgence);

        assertNotNull(updated);
        assertEquals("Agence Centrale Tunis", existing.getNom());
        assertEquals("Tunis", existing.getVille());
        verify(agenceRepository, times(1)).save(existing);
    }

    @Test
    void deleteById_WhenExists_ShouldDelete() {
        when(agenceRepository.existsById(1L)).thenReturn(true);

        agenceService.deleteById(1L);

        verify(agenceRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteById_WhenDoesNotExist_ShouldThrowResourceNotFoundException() {
        when(agenceRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> agenceService.deleteById(99L));
        verify(agenceRepository, never()).deleteById(99L);
    }

    @Test
    void hasVehicules_WhenVehiculesExist_ShouldReturnTrue() {
        validAgence.setIdAgence(1L);
        Vehicule v = new Vehicule();
        v.setIdVehicule(1L);
        validAgence.setVehicules(Set.of(v));

        when(agenceRepository.findById(1L)).thenReturn(Optional.of(validAgence));

        assertTrue(agenceService.hasVehicules(1L));
    }

    @Test
    void hasVehicules_WhenNoVehicules_ShouldReturnFalse() {
        validAgence.setIdAgence(1L);
        validAgence.setVehicules(new HashSet<>());

        when(agenceRepository.findById(1L)).thenReturn(Optional.of(validAgence));

        assertFalse(agenceService.hasVehicules(1L));
    }

    @Test
    void simuler_ShouldCalculateTotalAndReturnReportString() {
        validAgence.setIdAgence(1L);
        Vehicule v1 = new Vehicule();
        v1.setIdVehicule(1L);
        Vehicule v2 = new Vehicule();
        v2.setIdVehicule(2L);
        validAgence.setVehicules(Set.of(v1, v2));

        when(vehiculeService.calculTarif(v1, 5, VehiculeOffre.STANDARD)).thenReturn(250.0);
        when(vehiculeService.calculTarif(v2, 5, VehiculeOffre.STANDARD)).thenReturn(300.0);

        String rapport = agenceService.simuler(validAgence, 5, VehiculeOffre.STANDARD);

        assertNotNull(rapport);
        assertTrue(rapport.contains("total : 550.0"));
    }

    @Test
    void updateAvecEmployes_ShouldUpdateAgenceAddEmployesAndSetEffectif() {
        Agence existing = new Agence();
        existing.setIdAgence(1L);
        existing.setNom("Ancienne Agence");
        existing.setAdresse("Adresse");
        existing.setTelephone("71000000");
        existing.setVille("Tunis");
        existing.setEmployes(new HashSet<>());

        Employe emp1 = new Employe();
        emp1.setNom("Ali");
        emp1.setPrenom("Salah");
        emp1.setRole(RoleEmploye.AGENT);

        Employe emp2 = new Employe();
        emp2.setNom("Mouna");
        emp2.setPrenom("Gharbi");
        emp2.setRole(RoleEmploye.MANAGER);

        validAgence.setEmployes(Set.of(emp1, emp2));

        when(agenceRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(agenceRepository.save(any(Agence.class))).thenAnswer(inv -> inv.getArgument(0));

        Agence result = agenceService.updateAvecEmployes(1L, validAgence);

        assertNotNull(result);
        assertEquals(2, result.getEffectif());
        verify(employeService, times(1)).create(emp1);
        verify(employeService, times(1)).create(emp2);
        verify(agenceRepository, atLeastOnce()).save(any(Agence.class));
    }

    @Test
    void getAgencesWithVehiculeCount_ShouldReturnAgenceVehiculeCounts() {
        List<AgenceVehiculeCount> expected = List.of(
                new AgenceVehiculeCount("Agence Tunis", 5L),
                new AgenceVehiculeCount("Agence Sfax", 2L)
        );
        when(agenceRepository.countVehiculesByAgence()).thenReturn(expected);

        List<AgenceVehiculeCount> result = agenceService.getAgencesWithVehiculeCount();

        assertEquals(2, result.size());
        assertEquals("Agence Tunis", result.get(0).agence());
        assertEquals(5L, result.get(0).nbVehicules());
        verify(agenceRepository, times(1)).countVehiculesByAgence();
    }

    @Test
    void checkEffectif_ShouldReportIncoherencesAndSkipConsistentAgences() {
        List<AgenceVehiculeCount> agences = List.of(
                new AgenceVehiculeCount("Agence Tunis", 3, 2L),
                new AgenceVehiculeCount("Agence Sfax", 4, 4L)
        );
        when(agenceRepository.findAgencesWithEmployeCount()).thenReturn(agences);

        Logger logger = Logger.getLogger(AgenceLoggerReporter.class.getName());
        List<String> loggedMessages = new ArrayList<>();
        Handler testHandler = new Handler() {
            @Override
            public void publish(LogRecord logRecord) {
                loggedMessages.add(logRecord.getMessage());
            }

            @Override
            public void flush() {
                // No buffering used; nothing to flush
            }

            @Override
            public void close() {
                // No resources to release
            }
        };
        logger.addHandler(testHandler);
        try {
            agenceService.checkEffectif();
        } finally {
            logger.removeHandler(testHandler);
        }

        verify(agenceRepository, times(1)).findAgencesWithEmployeCount();
        assertTrue(loggedMessages.stream().anyMatch(m -> m.contains("verification de l'effectif")));
        assertTrue(loggedMessages.stream().anyMatch(m -> m.contains("Agence Tunis") && m.contains("effectif=3") && m.contains("nbEmployes=2")));
        assertFalse(loggedMessages.stream().anyMatch(m -> m.contains("Agence Sfax")));
    }
}
