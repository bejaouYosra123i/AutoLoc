package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BasicAgenceServiceImplTest {

    @Mock
    private IAgenceRepository repository;

    @InjectMocks
    private BasicAgenceServiceImpl basicAgenceService;

    private Agence validAgence;

    @BeforeEach
    void setUp() {
        validAgence = new Agence();
        validAgence.setNom("Agence Bardo");
        validAgence.setAdresse("Rue de la République");
        validAgence.setTelephone("71888999");
        validAgence.setVille("Bardo");
    }

    @Test
    void create_WhenValid_ShouldSaveAndReturn() {
        when(repository.save(any(Agence.class))).thenAnswer(inv -> {
            Agence a = inv.getArgument(0);
            a.setIdAgence(1L);
            return a;
        });

        Agence result = basicAgenceService.create(validAgence);

        assertNotNull(result);
        assertEquals(1L, result.getIdAgence());
        assertEquals("Agence Bardo", result.getNom());
        verify(repository, times(1)).save(validAgence);
    }

    @Test
    void create_WhenIdNotNull_ShouldThrowIllegalArgumentException() {
        validAgence.setIdAgence(1L);

        assertThrows(IllegalArgumentException.class, () -> basicAgenceService.create(validAgence));
        verify(repository, never()).save(any());
    }

    @Test
    void create_WhenNomIsBlank_ShouldThrowIllegalArgumentException() {
        validAgence.setNom("");

        assertThrows(IllegalArgumentException.class, () -> basicAgenceService.create(validAgence));
        verify(repository, never()).save(any());
    }

    @Test
    void findById_WhenExists_ShouldReturnAgence() {
        validAgence.setIdAgence(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(validAgence));

        Agence result = basicAgenceService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getIdAgence());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void findById_WhenDoesNotExist_ShouldThrowResourceNotFoundException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> basicAgenceService.findById(99L));
        verify(repository, times(1)).findById(99L);
    }

    @Test
    void findAll_ShouldReturnEmptyList() {
        List<Agence> list = basicAgenceService.findAll();

        assertNotNull(list);
        assertTrue(list.isEmpty());
    }

    @Test
    void update_WhenValid_ShouldUpdateAndSave() {
        Agence existing = new Agence();
        existing.setIdAgence(1L);
        existing.setNom("Ancien");
        existing.setAdresse("Ancienne");
        existing.setTelephone("71000000");

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Agence.class))).thenAnswer(inv -> inv.getArgument(0));

        Agence updated = basicAgenceService.update(1L, validAgence);

        assertNotNull(updated);
        assertEquals("Agence Bardo", existing.getNom());
        assertEquals("71888999", existing.getTelephone());
        verify(repository, times(1)).save(existing);
    }

    @Test
    void deleteById_WhenExists_ShouldDelete() {
        when(repository.existsById(1L)).thenReturn(true);

        basicAgenceService.deleteById(1L);

        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void deleteById_WhenDoesNotExist_ShouldThrowResourceNotFoundException() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> basicAgenceService.deleteById(99L));
        verify(repository, never()).deleteById(99L);
    }

    @Test
    void hasVehicules_ShouldReturnFalse() {
        assertFalse(basicAgenceService.hasVehicules(1L));
    }

    @Test
    void simuler_ShouldReturnEmptyString() {
        assertEquals("", basicAgenceService.simuler(validAgence, 5, VehiculeOffre.STANDARD));
    }

    @Test
    void updateAvecEmployes_ShouldReturnNull() {
        assertNull(basicAgenceService.updateAvecEmployes(1L, validAgence));
    }
}
