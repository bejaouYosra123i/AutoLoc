package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.OffreStrategy;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehiculeServiceImplTest {

    @Mock
    private IVehiculeRepository vehiculeRepository;

    @Mock
    private IAgenceRepository agenceRepository;

    @Mock
    private IEquipementRepository equipementRepository;

    @Mock
    private OffreStrategy offreStrategy;

    private Map<String, OffreStrategy> offres;
    private VehiculeServiceImpl vehiculeService;
    private Vehicule validVehicule;
    private Agence agence;

    @BeforeEach
    void setUp() {
        offres = new HashMap<>();
        offres.put("STANDARD", offreStrategy);

        vehiculeService = new VehiculeServiceImpl(
                vehiculeRepository,
                offres,
                agenceRepository,
                equipementRepository
        );

        agence = new Agence();
        agence.setIdAgence(1L);
        agence.setNom("Agence Tunis");

        validVehicule = new Vehicule();
        validVehicule.setImmatriculation("123TU456");
        validVehicule.setMarque("Peugeot");
        validVehicule.setModele("208");
        validVehicule.setCategorie(CategorieVehicule.BERLINE);
        validVehicule.setTarifJournalier(new BigDecimal("90.00"));
        validVehicule.setStatut(StatutVehicule.DISPONIBLE);
        validVehicule.setAgence(agence);
        validVehicule.setEquipements(new HashSet<>());
    }

    @Test
    void create_WhenValid_ShouldSaveAndReturn() {
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(inv -> {
            Vehicule v = inv.getArgument(0);
            v.setIdVehicule(1L);
            return v;
        });

        Vehicule result = vehiculeService.create(validVehicule);

        assertNotNull(result);
        assertEquals(1L, result.getIdVehicule());
        assertEquals("123TU456", result.getImmatriculation());
        verify(vehiculeRepository, times(1)).save(validVehicule);
    }

    @Test
    void create_WhenIdNotNull_ShouldThrowIllegalArgumentException() {
        validVehicule.setIdVehicule(5L);

        assertThrows(IllegalArgumentException.class, () -> vehiculeService.create(validVehicule));
        verify(vehiculeRepository, never()).save(any());
    }

    @Test
    void create_WhenImmatriculationIsBlank_ShouldThrowIllegalArgumentException() {
        validVehicule.setImmatriculation("");

        assertThrows(IllegalArgumentException.class, () -> vehiculeService.create(validVehicule));
        verify(vehiculeRepository, never()).save(any());
    }

    @Test
    void create_WhenAgenceIsNull_ShouldThrowIllegalArgumentException() {
        validVehicule.setAgence(null);

        assertThrows(IllegalArgumentException.class, () -> vehiculeService.create(validVehicule));
        verify(vehiculeRepository, never()).save(any());
    }

    @Test
    void findById_WhenExists_ShouldReturn() {
        validVehicule.setIdVehicule(1L);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(validVehicule));

        Vehicule result = vehiculeService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getIdVehicule());
        verify(vehiculeRepository, times(1)).findById(1L);
    }

    @Test
    void findById_WhenDoesNotExist_ShouldThrowResourceNotFoundException() {
        when(vehiculeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> vehiculeService.findById(99L));
        verify(vehiculeRepository, times(1)).findById(99L);
    }

    @Test
    void findAll_ShouldReturnList() {
        validVehicule.setIdVehicule(1L);
        when(vehiculeRepository.findAll()).thenReturn(List.of(validVehicule));

        List<Vehicule> list = vehiculeService.findAll();

        assertNotNull(list);
        assertEquals(1, list.size());
        verify(vehiculeRepository, times(1)).findAll();
    }

    @Test
    void update_WhenValid_ShouldUpdateFieldsAndSave() {
        Vehicule existing = new Vehicule();
        existing.setIdVehicule(1L);
        existing.setImmatriculation("000TU000");
        existing.setMarque("Renault");
        existing.setModele("Clio");
        existing.setCategorie(CategorieVehicule.BERLINE);
        existing.setTarifJournalier(new BigDecimal("70.00"));
        existing.setStatut(StatutVehicule.DISPONIBLE);
        existing.setAgence(agence);

        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(inv -> inv.getArgument(0));

        Vehicule updated = vehiculeService.update(1L, validVehicule);

        assertNotNull(updated);
        assertEquals("Peugeot", existing.getMarque());
        assertEquals("123TU456", existing.getImmatriculation());
        verify(vehiculeRepository, times(1)).save(existing);
    }

    @Test
    void deleteById_WhenExists_ShouldDelete() {
        when(vehiculeRepository.existsById(1L)).thenReturn(true);

        vehiculeService.deleteById(1L);

        verify(vehiculeRepository, times(1)).deleteById(1L);
    }

    @Test
    void calculTarif_WhenStrategyExists_ShouldReturnCalculatedAmount() {
        when(offreStrategy.calculer(90.00, 3)).thenReturn(270.00);

        double total = vehiculeService.calculTarif(validVehicule, 3, VehiculeOffre.STANDARD);

        assertEquals(270.00, total, 0.001);
        verify(offreStrategy, times(1)).calculer(90.00, 3);
    }

    @Test
    void calculTarif_WhenStrategyRegisteredWithCamelCaseBeanName_ShouldFindAndCalculate() {
        offres.clear();
        offres.put("longueDuree", offreStrategy);
        when(offreStrategy.calculer(90.00, 10)).thenReturn(600.00);

        double total = vehiculeService.calculTarif(validVehicule, 10, VehiculeOffre.LONGUE_DUREE);

        assertEquals(600.00, total, 0.001);
        verify(offreStrategy, times(1)).calculer(90.00, 10);
    }

    @Test
    void calculTarif_WhenStrategyNotFound_ShouldThrowIllegalArgumentException() {
        offres.clear();

        assertThrows(IllegalArgumentException.class,
                () -> vehiculeService.calculTarif(validVehicule, 3, VehiculeOffre.STANDARD));
    }

    @Test
    void desaffecte_ById_ShouldSetAgenceNullAndSave() {
        validVehicule.setIdVehicule(1L);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(validVehicule));
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(inv -> inv.getArgument(0));

        Vehicule result = vehiculeService.desaffecte(1L);

        assertNotNull(result);
        assertNull(result.getAgence());
        verify(vehiculeRepository, times(1)).save(validVehicule);
    }

    @Test
    void desaffecte_TwoArgs_ShouldSetAgenceAndSave() {
        validVehicule.setIdVehicule(1L);
        Agence newAgence = new Agence();
        newAgence.setIdAgence(2L);
        newAgence.setNom("Agence Sousse");

        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(validVehicule));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(newAgence));
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(inv -> inv.getArgument(0));

        Vehicule result = vehiculeService.desaffecte(1L, 2L);

        assertNotNull(result);
        assertEquals(newAgence, result.getAgence());
        verify(vehiculeRepository, times(1)).save(validVehicule);
    }

    @Test
    void affecteEquipement_WhenBothExist_ShouldAddAndSave() {
        validVehicule.setIdVehicule(1L);
        Equipement eq = new Equipement();
        eq.setIdEquipement(10L);
        eq.setLibelle("Siège bébé");

        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(validVehicule));
        when(equipementRepository.findById(10L)).thenReturn(Optional.of(eq));
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipement result = vehiculeService.affecteEquipement(1L, 10L);

        assertNotNull(result);
        assertEquals(10L, result.getIdEquipement());
        assertTrue(validVehicule.getEquipements().contains(eq));
        verify(vehiculeRepository, times(1)).save(validVehicule);
    }

    @Test
    void affecteEquipement_WhenEquipementNotFound_ShouldThrowResourceNotFoundException() {
        validVehicule.setIdVehicule(1L);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(validVehicule));
        when(equipementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> vehiculeService.affecteEquipement(1L, 99L));
        verify(vehiculeRepository, never()).save(any());
    }

    @Test
    void getByImmatriculation_WhenFound_ShouldReturnVehicule() {
        when(vehiculeRepository.findByImmatriculationJpql("123TU456")).thenReturn(Optional.of(validVehicule));

        Vehicule result = vehiculeService.getByImmatriculation("123TU456");

        assertNotNull(result);
        assertEquals("123TU456", result.getImmatriculation());
        verify(vehiculeRepository, times(1)).findByImmatriculationJpql("123TU456");
    }

    @Test
    void getByImmatriculation_WhenNotFound_ShouldThrowResourceNotFoundException() {
        when(vehiculeRepository.findByImmatriculationJpql("INCONNU")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> vehiculeService.getByImmatriculation("INCONNU"));
        verify(vehiculeRepository, times(1)).findByImmatriculationJpql("INCONNU");
    }

    @Test
    void rechercherParEffectifAgenceMin_ShouldReturnMatchingVehicules() {
        when(vehiculeRepository.findByAgenceEffectifGreaterThanEqual(10)).thenReturn(List.of(validVehicule));

        List<Vehicule> result = vehiculeService.rechercherParEffectifAgenceMin(10);

        assertEquals(1, result.size());
        assertEquals(validVehicule, result.get(0));
        verify(vehiculeRepository, times(1)).findByAgenceEffectifGreaterThanEqual(10);
    }

    @Test
    void getAllMarques_ShouldReturnDistinctMarques() {
        when(vehiculeRepository.findAllMarques()).thenReturn(List.of("Renault", "Peugeot"));

        List<String> result = vehiculeService.getAllMarques();

        assertEquals(List.of("Renault", "Peugeot"), result);
        verify(vehiculeRepository, times(1)).findAllMarques();
    }

    @Test
    void rechercherTarifSuperieurMoyenne_ShouldReturnVehiculesOrderedDesc() {
        when(vehiculeRepository.findVehiculesTarifSuperieurMoyenne()).thenReturn(List.of(validVehicule));

        List<Vehicule> result = vehiculeService.rechercherTarifSuperieurMoyenne();

        assertEquals(1, result.size());
        assertEquals(validVehicule, result.get(0));
        verify(vehiculeRepository, times(1)).findVehiculesTarifSuperieurMoyenne();
    }

    @Test
    void ajouterVehiculeParDefaut_ShouldCreateVehiculeWithCurrentDateInImmatriculation() {
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(inv -> {
            Vehicule v = inv.getArgument(0);
            v.setIdVehicule(10L);
            return v;
        });

        Vehicule result = vehiculeService.ajouterVehiculeParDefaut();
        String expectedDate = java.time.LocalDate.now(java.time.ZoneId.systemDefault())
                .format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);

        assertNotNull(result);
        assertEquals(10L, result.getIdVehicule());
        assertNotNull(result.getImmatriculation());
        assertTrue(result.getImmatriculation().startsWith("DEF-" + expectedDate));
        assertEquals("Renault", result.getMarque());
        assertEquals("Clio", result.getModele());
        assertEquals(CategorieVehicule.CITADINE, result.getCategorie());
        assertEquals(new BigDecimal("50.00"), result.getTarifJournalier());
        assertEquals(StatutVehicule.DISPONIBLE, result.getStatut());
        verify(vehiculeRepository, times(1)).save(any(Vehicule.class));
    }
}
