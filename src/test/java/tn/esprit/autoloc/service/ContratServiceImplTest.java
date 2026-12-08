package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContratServiceImplTest {

    @Mock
    private IContratRepository contratRepository;

    @InjectMocks
    private ContratServiceImpl contratService;

    private Contrat validContrat;

    @BeforeEach
    void setUp() {
        validContrat = new Contrat();
        validContrat.setDateSignature(LocalDate.of(2025, 2, 1));
        validContrat.setMontantTotal(new BigDecimal("1500.00"));
        validContrat.setValide(true);
    }

    @Test
    void create_WhenValid_ShouldSaveAndReturnContrat() {
        when(contratRepository.save(any(Contrat.class))).thenAnswer(inv -> {
            Contrat c = inv.getArgument(0);
            c.setIdContrat(1L);
            return c;
        });

        Contrat result = contratService.create(validContrat);

        assertNotNull(result);
        assertEquals(1L, result.getIdContrat());
        assertEquals(new BigDecimal("1500.00"), result.getMontantTotal());
        verify(contratRepository, times(1)).save(validContrat);
    }

    @Test
    void create_WhenIdIsNotNull_ShouldThrowIllegalArgumentException() {
        validContrat.setIdContrat(5L);

        assertThrows(IllegalArgumentException.class, () -> contratService.create(validContrat));
        verify(contratRepository, never()).save(any());
    }

    @Test
    void create_WhenDateSignatureIsNull_ShouldThrowIllegalArgumentException() {
        validContrat.setDateSignature(null);

        assertThrows(IllegalArgumentException.class, () -> contratService.create(validContrat));
        verify(contratRepository, never()).save(any());
    }

    @Test
    void create_WhenMontantTotalIsNull_ShouldThrowIllegalArgumentException() {
        validContrat.setMontantTotal(null);

        assertThrows(IllegalArgumentException.class, () -> contratService.create(validContrat));
        verify(contratRepository, never()).save(any());
    }

    @Test
    void findById_WhenExists_ShouldReturnContrat() {
        validContrat.setIdContrat(1L);
        when(contratRepository.findById(1L)).thenReturn(Optional.of(validContrat));

        Contrat result = contratService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getIdContrat());
        verify(contratRepository, times(1)).findById(1L);
    }

    @Test
    void findById_WhenDoesNotExist_ShouldThrowResourceNotFoundException() {
        when(contratRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> contratService.findById(99L));
        verify(contratRepository, times(1)).findById(99L);
    }

    @Test
    void findAll_ShouldReturnList() {
        validContrat.setIdContrat(1L);
        when(contratRepository.findAll()).thenReturn(List.of(validContrat));

        List<Contrat> list = contratService.findAll();

        assertNotNull(list);
        assertEquals(1, list.size());
        verify(contratRepository, times(1)).findAll();
    }

    @Test
    void update_WhenValid_ShouldUpdateFieldsAndSave() {
        Contrat existing = new Contrat();
        existing.setIdContrat(1L);
        existing.setDateSignature(LocalDate.of(2024, 1, 1));
        existing.setMontantTotal(new BigDecimal("1000.00"));
        existing.setValide(false);

        when(contratRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(contratRepository.save(any(Contrat.class))).thenAnswer(inv -> inv.getArgument(0));

        Contrat updated = contratService.update(1L, validContrat);

        assertNotNull(updated);
        assertEquals(new BigDecimal("1500.00"), existing.getMontantTotal());
        assertTrue(existing.isValide());
        verify(contratRepository, times(1)).save(existing);
    }

    @Test
    void deleteById_WhenExists_ShouldDelete() {
        when(contratRepository.existsById(1L)).thenReturn(true);

        contratService.deleteById(1L);

        verify(contratRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteById_WhenDoesNotExist_ShouldThrowResourceNotFoundException() {
        when(contratRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> contratService.deleteById(99L));
        verify(contratRepository, never()).deleteById(99L);
    }

    @Test
    void getContratsAnneeEnCours_ShouldReturnContratsSignedInCurrentYear() {
        int annee = LocalDate.now(java.time.ZoneId.systemDefault()).getYear();
        LocalDate debut = LocalDate.of(annee, 1, 1);
        LocalDate fin = LocalDate.of(annee, 12, 31);
        when(contratRepository.findByDateSignatureBetween(debut, fin)).thenReturn(List.of(validContrat));

        List<Contrat> result = contratService.getContratsAnneeEnCours();

        assertEquals(1, result.size());
        assertEquals(validContrat, result.get(0));
        verify(contratRepository, times(1)).findByDateSignatureBetween(debut, fin);
    }
}
