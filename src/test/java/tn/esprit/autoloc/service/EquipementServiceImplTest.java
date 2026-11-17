package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEquipementRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipementServiceImplTest {

    @Mock
    private IEquipementRepository equipementRepository;

    @InjectMocks
    private EquipementServiceImpl equipementService;

    private Equipement validEquipement;

    @BeforeEach
    void setUp() {
        validEquipement = new Equipement();
        validEquipement.setLibelle("GPS Navigation");
    }

    @Test
    void create_WhenValid_ShouldSaveAndReturn() {
        when(equipementRepository.save(any(Equipement.class))).thenAnswer(inv -> {
            Equipement e = inv.getArgument(0);
            e.setIdEquipement(1L);
            return e;
        });

        Equipement result = equipementService.create(validEquipement);

        assertNotNull(result);
        assertEquals(1L, result.getIdEquipement());
        assertEquals("GPS Navigation", result.getLibelle());
        verify(equipementRepository, times(1)).save(validEquipement);
    }

    @Test
    void create_WhenIdNotNull_ShouldThrowIllegalArgumentException() {
        validEquipement.setIdEquipement(3L);

        assertThrows(IllegalArgumentException.class, () -> equipementService.create(validEquipement));
        verify(equipementRepository, never()).save(any());
    }

    @Test
    void create_WhenLibelleIsBlank_ShouldThrowIllegalArgumentException() {
        validEquipement.setLibelle("   ");

        assertThrows(IllegalArgumentException.class, () -> equipementService.create(validEquipement));
        verify(equipementRepository, never()).save(any());
    }

    @Test
    void findById_WhenExists_ShouldReturn() {
        validEquipement.setIdEquipement(1L);
        when(equipementRepository.findById(1L)).thenReturn(Optional.of(validEquipement));

        Equipement result = equipementService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getIdEquipement());
        verify(equipementRepository, times(1)).findById(1L);
    }

    @Test
    void findById_WhenDoesNotExist_ShouldThrowResourceNotFoundException() {
        when(equipementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> equipementService.findById(99L));
        verify(equipementRepository, times(1)).findById(99L);
    }

    @Test
    void findAll_ShouldReturnList() {
        validEquipement.setIdEquipement(1L);
        when(equipementRepository.findAll()).thenReturn(List.of(validEquipement));

        List<Equipement> list = equipementService.findAll();

        assertNotNull(list);
        assertEquals(1, list.size());
        verify(equipementRepository, times(1)).findAll();
    }

    @Test
    void update_WhenValid_ShouldUpdateLibelleAndSave() {
        Equipement existing = new Equipement();
        existing.setIdEquipement(1L);
        existing.setLibelle("Ancien GPS");

        when(equipementRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(equipementRepository.save(any(Equipement.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipement updated = equipementService.update(1L, validEquipement);

        assertNotNull(updated);
        assertEquals("GPS Navigation", existing.getLibelle());
        verify(equipementRepository, times(1)).save(existing);
    }

    @Test
    void deleteById_WhenExists_ShouldDelete() {
        when(equipementRepository.existsById(1L)).thenReturn(true);

        equipementService.deleteById(1L);

        verify(equipementRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteById_WhenDoesNotExist_ShouldThrowResourceNotFoundException() {
        when(equipementRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> equipementService.deleteById(99L));
        verify(equipementRepository, never()).deleteById(99L);
    }

    @Test
    void desaffecte_ShouldReturnNull() {
        assertNull(equipementService.desaffecte(1L, 2L));
    }
}
