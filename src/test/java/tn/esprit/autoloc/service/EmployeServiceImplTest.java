package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEmployeRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeServiceImplTest {

    @Mock
    private IEmployeRepository employeRepository;

    @InjectMocks
    private EmployeServiceImpl employeService;

    private Employe validEmploye;
    private Agence agence;

    @BeforeEach
    void setUp() {
        agence = new Agence();
        agence.setIdAgence(1L);
        agence.setNom("Agence Centrale");

        validEmploye = new Employe();
        validEmploye.setNom("Trabelsi");
        validEmploye.setPrenom("Karim");
        validEmploye.setRole(RoleEmploye.AGENT);
        validEmploye.setAgence(agence);
    }

    @Test
    void create_WhenValid_ShouldSaveAndReturnEmploye() {
        when(employeRepository.save(any(Employe.class))).thenAnswer(inv -> {
            Employe e = inv.getArgument(0);
            e.setIdEmploye(1L);
            return e;
        });

        Employe result = employeService.create(validEmploye);

        assertNotNull(result);
        assertEquals(1L, result.getIdEmploye());
        assertEquals("Trabelsi", result.getNom());
        verify(employeRepository, times(1)).save(validEmploye);
    }

    @Test
    void create_WhenIdNotNull_ShouldThrowIllegalArgumentException() {
        validEmploye.setIdEmploye(2L);

        assertThrows(IllegalArgumentException.class, () -> employeService.create(validEmploye));
        verify(employeRepository, never()).save(any());
    }

    @Test
    void create_WhenNomIsBlank_ShouldThrowIllegalArgumentException() {
        validEmploye.setNom("");

        assertThrows(IllegalArgumentException.class, () -> employeService.create(validEmploye));
        verify(employeRepository, never()).save(any());
    }

    @Test
    void create_WhenRoleIsNull_ShouldThrowIllegalArgumentException() {
        validEmploye.setRole(null);

        assertThrows(IllegalArgumentException.class, () -> employeService.create(validEmploye));
        verify(employeRepository, never()).save(any());
    }

    @Test
    void create_WhenAgenceIsNull_ShouldThrowIllegalArgumentException() {
        validEmploye.setAgence(null);

        assertThrows(IllegalArgumentException.class, () -> employeService.create(validEmploye));
        verify(employeRepository, never()).save(any());
    }

    @Test
    void findById_WhenExists_ShouldReturnEmploye() {
        validEmploye.setIdEmploye(1L);
        when(employeRepository.findById(1L)).thenReturn(Optional.of(validEmploye));

        Employe result = employeService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getIdEmploye());
        verify(employeRepository, times(1)).findById(1L);
    }

    @Test
    void findById_WhenDoesNotExist_ShouldThrowResourceNotFoundException() {
        when(employeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeService.findById(99L));
        verify(employeRepository, times(1)).findById(99L);
    }

    @Test
    void findAll_ShouldReturnList() {
        validEmploye.setIdEmploye(1L);
        when(employeRepository.findAll()).thenReturn(List.of(validEmploye));

        List<Employe> list = employeService.findAll();

        assertNotNull(list);
        assertEquals(1, list.size());
        verify(employeRepository, times(1)).findAll();
    }

    @Test
    void update_WhenValid_ShouldUpdateFieldsAndSave() {
        Employe existing = new Employe();
        existing.setIdEmploye(1L);
        existing.setNom("Ancien");
        existing.setPrenom("Prenom");
        existing.setRole(RoleEmploye.MANAGER);
        existing.setAgence(agence);

        when(employeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeRepository.save(any(Employe.class))).thenAnswer(inv -> inv.getArgument(0));

        Employe updated = employeService.update(1L, validEmploye);

        assertNotNull(updated);
        assertEquals("Trabelsi", existing.getNom());
        assertEquals(RoleEmploye.AGENT, existing.getRole());
        verify(employeRepository, times(1)).save(existing);
    }

    @Test
    void deleteById_WhenExists_ShouldDelete() {
        when(employeRepository.existsById(1L)).thenReturn(true);

        employeService.deleteById(1L);

        verify(employeRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteById_WhenDoesNotExist_ShouldThrowResourceNotFoundException() {
        when(employeRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> employeService.deleteById(99L));
        verify(employeRepository, never()).deleteById(99L);
    }

    @Test
    void desaffecte_ShouldReturnNull() {
        assertNull(employeService.desaffecte(1L, 2L));
    }
}
