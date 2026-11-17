package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IMaintenanceRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MaintenanceServiceImplTest {

    @Mock
    private IMaintenanceRepository maintenanceRepository;

    @InjectMocks
    private MaintenanceServiceImpl maintenanceService;

    private Maintenance validMaintenance;
    private Vehicule vehicule;

    @BeforeEach
    void setUp() {
        vehicule = new Vehicule();
        vehicule.setIdVehicule(1L);
        vehicule.setImmatriculation("123TU456");

        validMaintenance = new Maintenance();
        validMaintenance.setDateDebut(LocalDate.of(2025, 3, 1));
        validMaintenance.setDateFin(LocalDate.of(2025, 3, 5));
        validMaintenance.setDescription("Vidange et filtres");
        validMaintenance.setVehicule(vehicule);
    }

    @Test
    void create_WhenValid_ShouldSaveAndReturn() {
        when(maintenanceRepository.save(any(Maintenance.class))).thenAnswer(inv -> {
            Maintenance m = inv.getArgument(0);
            m.setIdMaintenance(1L);
            return m;
        });

        Maintenance result = maintenanceService.create(validMaintenance);

        assertNotNull(result);
        assertEquals(1L, result.getIdMaintenance());
        assertEquals("Vidange et filtres", result.getDescription());
        verify(maintenanceRepository, times(1)).save(validMaintenance);
    }

    @Test
    void create_WhenIdNotNull_ShouldThrowIllegalArgumentException() {
        validMaintenance.setIdMaintenance(4L);

        assertThrows(IllegalArgumentException.class, () -> maintenanceService.create(validMaintenance));
        verify(maintenanceRepository, never()).save(any());
    }

    @Test
    void create_WhenDateDebutIsNull_ShouldThrowIllegalArgumentException() {
        validMaintenance.setDateDebut(null);

        assertThrows(IllegalArgumentException.class, () -> maintenanceService.create(validMaintenance));
        verify(maintenanceRepository, never()).save(any());
    }

    @Test
    void create_WhenVehiculeIsNull_ShouldThrowIllegalArgumentException() {
        validMaintenance.setVehicule(null);

        assertThrows(IllegalArgumentException.class, () -> maintenanceService.create(validMaintenance));
        verify(maintenanceRepository, never()).save(any());
    }

    @Test
    void findById_WhenExists_ShouldReturn() {
        validMaintenance.setIdMaintenance(1L);
        when(maintenanceRepository.findById(1L)).thenReturn(Optional.of(validMaintenance));

        Maintenance result = maintenanceService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getIdMaintenance());
        verify(maintenanceRepository, times(1)).findById(1L);
    }

    @Test
    void findById_WhenDoesNotExist_ShouldThrowResourceNotFoundException() {
        when(maintenanceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> maintenanceService.findById(99L));
        verify(maintenanceRepository, times(1)).findById(99L);
    }

    @Test
    void findAll_ShouldReturnList() {
        validMaintenance.setIdMaintenance(1L);
        when(maintenanceRepository.findAll()).thenReturn(List.of(validMaintenance));

        List<Maintenance> list = maintenanceService.findAll();

        assertNotNull(list);
        assertEquals(1, list.size());
        verify(maintenanceRepository, times(1)).findAll();
    }

    @Test
    void update_WhenValid_ShouldUpdateFieldsAndSave() {
        Maintenance existing = new Maintenance();
        existing.setIdMaintenance(1L);
        existing.setDateDebut(LocalDate.of(2025, 2, 1));
        existing.setDescription("Ancienne description");
        existing.setVehicule(vehicule);

        when(maintenanceRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(maintenanceRepository.save(any(Maintenance.class))).thenAnswer(inv -> inv.getArgument(0));

        Maintenance updated = maintenanceService.update(1L, validMaintenance);

        assertNotNull(updated);
        assertEquals("Vidange et filtres", existing.getDescription());
        assertEquals(LocalDate.of(2025, 3, 1), existing.getDateDebut());
        verify(maintenanceRepository, times(1)).save(existing);
    }

    @Test
    void deleteById_WhenExists_ShouldDelete() {
        when(maintenanceRepository.existsById(1L)).thenReturn(true);

        maintenanceService.deleteById(1L);

        verify(maintenanceRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteById_WhenDoesNotExist_ShouldThrowResourceNotFoundException() {
        when(maintenanceRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> maintenanceService.deleteById(99L));
        verify(maintenanceRepository, never()).deleteById(99L);
    }

    @Test
    void desaffecte_ShouldReturnNull() {
        assertNull(maintenanceService.desaffecte(1L, 2L));
    }
}
