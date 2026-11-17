package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {

    @Mock
    private IReservationRepository reservationRepository;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    private Reservation validReservation;
    private Vehicule vehicule;
    private Client client;

    @BeforeEach
    void setUp() {
        vehicule = new Vehicule();
        vehicule.setIdVehicule(1L);

        client = new Client();
        client.setIdClient(1L);

        validReservation = new Reservation();
        validReservation.setDateDebut(LocalDate.of(2025, 5, 1));
        validReservation.setDateFin(LocalDate.of(2025, 5, 10));
        validReservation.setStatut(StatutReservation.CONFIRMEE);
        validReservation.setVehicule(vehicule);
        validReservation.setClient(client);
    }

    @Test
    void create_WhenValid_ShouldSaveAndReturn() {
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            r.setIdReservation(1L);
            return r;
        });

        Reservation result = reservationService.create(validReservation);

        assertNotNull(result);
        assertEquals(1L, result.getIdReservation());
        assertEquals(StatutReservation.CONFIRMEE, result.getStatut());
        verify(reservationRepository, times(1)).save(validReservation);
    }

    @Test
    void create_WhenIdNotNull_ShouldThrowIllegalArgumentException() {
        validReservation.setIdReservation(7L);

        assertThrows(IllegalArgumentException.class, () -> reservationService.create(validReservation));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void create_WhenClientIsNull_ShouldThrowIllegalArgumentException() {
        validReservation.setClient(null);

        assertThrows(IllegalArgumentException.class, () -> reservationService.create(validReservation));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void create_WhenVehiculeIsNull_ShouldThrowIllegalArgumentException() {
        validReservation.setVehicule(null);

        assertThrows(IllegalArgumentException.class, () -> reservationService.create(validReservation));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void findById_WhenExists_ShouldReturn() {
        validReservation.setIdReservation(1L);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(validReservation));

        Reservation result = reservationService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getIdReservation());
        verify(reservationRepository, times(1)).findById(1L);
    }

    @Test
    void findById_WhenDoesNotExist_ShouldThrowResourceNotFoundException() {
        when(reservationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reservationService.findById(99L));
        verify(reservationRepository, times(1)).findById(99L);
    }

    @Test
    void findAll_ShouldReturnList() {
        validReservation.setIdReservation(1L);
        when(reservationRepository.findAll()).thenReturn(List.of(validReservation));

        List<Reservation> list = reservationService.findAll();

        assertNotNull(list);
        assertEquals(1, list.size());
        verify(reservationRepository, times(1)).findAll();
    }

    @Test
    void update_WhenValid_ShouldUpdateFieldsAndSave() {
        Reservation existing = new Reservation();
        existing.setIdReservation(1L);
        existing.setDateDebut(LocalDate.of(2025, 4, 1));
        existing.setDateFin(LocalDate.of(2025, 4, 5));
        existing.setStatut(StatutReservation.EN_ATTENTE);
        existing.setVehicule(vehicule);
        existing.setClient(client);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        Reservation updated = reservationService.update(1L, validReservation);

        assertNotNull(updated);
        assertEquals(StatutReservation.CONFIRMEE, existing.getStatut());
        assertEquals(LocalDate.of(2025, 5, 1), existing.getDateDebut());
        verify(reservationRepository, times(1)).save(existing);
    }

    @Test
    void deleteById_WhenExists_ShouldDelete() {
        when(reservationRepository.existsById(1L)).thenReturn(true);

        reservationService.deleteById(1L);

        verify(reservationRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteById_WhenDoesNotExist_ShouldThrowResourceNotFoundException() {
        when(reservationRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> reservationService.deleteById(99L));
        verify(reservationRepository, never()).deleteById(99L);
    }

    @Test
    void desaffecte_ShouldReturnNull() {
        assertNull(reservationService.desaffecte(1L, 2L));
    }
}
