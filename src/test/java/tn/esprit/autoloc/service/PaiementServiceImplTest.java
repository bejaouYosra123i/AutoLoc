package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IPaiementRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaiementServiceImplTest {

    @Mock
    private IPaiementRepository paiementRepository;

    @InjectMocks
    private PaiementServiceImpl paiementService;

    private Paiement validPaiement;
    private Contrat contrat;

    @BeforeEach
    void setUp() {
        contrat = new Contrat();
        contrat.setIdContrat(1L);

        validPaiement = new Paiement();
        validPaiement.setMontant(new BigDecimal("350.00"));
        validPaiement.setDatePaiement(LocalDate.of(2025, 4, 10));
        validPaiement.setModePaiement(ModePaiement.CARTE);
        validPaiement.setContrat(contrat);
    }

    @Test
    void create_ShouldThrowUnsupportedOperationException() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class,
                () -> paiementService.create(validPaiement));
        assertEquals("Paiement en lecture seule", ex.getMessage());
        verifyNoInteractions(paiementRepository);
    }

    @Test
    void update_ShouldThrowUnsupportedOperationException() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class,
                () -> paiementService.update(1L, validPaiement));
        assertEquals("Paiement en lecture seule", ex.getMessage());
        verifyNoInteractions(paiementRepository);
    }

    @Test
    void deleteById_ShouldThrowUnsupportedOperationException() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class,
                () -> paiementService.deleteById(1L));
        assertEquals("Paiement en lecture seule", ex.getMessage());
        verifyNoInteractions(paiementRepository);
    }

    @Test
    void findById_WhenExists_ShouldReturnPaiement() {
        validPaiement.setIdPaiement(1L);
        when(paiementRepository.findById(1L)).thenReturn(Optional.of(validPaiement));

        Paiement result = paiementService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getIdPaiement());
        assertEquals(new BigDecimal("350.00"), result.getMontant());
        verify(paiementRepository, times(1)).findById(1L);
    }

    @Test
    void findById_WhenDoesNotExist_ShouldThrowResourceNotFoundException() {
        when(paiementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> paiementService.findById(99L));
        verify(paiementRepository, times(1)).findById(99L);
    }

    @Test
    void findAll_ShouldReturnListOfPaiements() {
        validPaiement.setIdPaiement(1L);
        when(paiementRepository.findAll()).thenReturn(List.of(validPaiement));

        List<Paiement> list = paiementService.findAll();

        assertNotNull(list);
        assertEquals(1, list.size());
        verify(paiementRepository, times(1)).findAll();
    }

    @Test
    void check_WhenAllFieldsPresent_ShouldReturnTrue() {
        assertTrue(paiementService.check(validPaiement, true));
    }

    @Test
    void check_WhenMontantIsNull_ShouldReturnFalse() {
        validPaiement.setMontant(null);
        assertFalse(paiementService.check(validPaiement, true));
    }

    @Test
    void desaffecte_ShouldReturnNull() {
        assertNull(paiementService.desaffecte(1L, 2L));
    }
}
