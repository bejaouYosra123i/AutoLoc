package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private IClientRepository clientRepository;

    @InjectMocks
    private ClientServiceImpl clientService;

    private Client validClient;

    @BeforeEach
    void setUp() {
        validClient = new Client();
        validClient.setNom("Ben Salah");
        validClient.setPrenom("Ahmed");
        validClient.setEmail("ahmed.bensalah@email.com");
        validClient.setTelephone("20111222");
        validClient.setNumPermis("B-123456");
        validClient.setDateInscription(LocalDate.of(2025, 1, 15));
    }

    @Test
    void create_WhenValidClient_ShouldSaveAndReturnClient() {
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> {
            Client c = invocation.getArgument(0);
            c.setIdClient(1L);
            return c;
        });

        Client created = clientService.create(validClient);

        assertNotNull(created);
        assertEquals(1L, created.getIdClient());
        assertEquals("Ben Salah", created.getNom());
        verify(clientRepository, times(1)).save(validClient);
    }

    @Test
    void create_WhenIdIsNotNull_ShouldThrowIllegalArgumentException() {
        validClient.setIdClient(10L);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> clientService.create(validClient));
        assertTrue(ex.getMessage().contains("identifiant non null"));
        verify(clientRepository, never()).save(any());
    }

    @Test
    void create_WhenRequiredFieldIsBlank_ShouldThrowIllegalArgumentException() {
        validClient.setNom("  ");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> clientService.create(validClient));
        assertTrue(ex.getMessage().contains("invalide"));
        verify(clientRepository, never()).save(any());
    }

    @Test
    void findById_WhenClientExists_ShouldReturnClient() {
        validClient.setIdClient(1L);
        when(clientRepository.findById(1L)).thenReturn(Optional.of(validClient));

        Client result = clientService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getIdClient());
        assertEquals("Ahmed", result.getPrenom());
        verify(clientRepository, times(1)).findById(1L);
    }

    @Test
    void findById_WhenClientDoesNotExist_ShouldThrowResourceNotFoundException() {
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> clientService.findById(99L));
        verify(clientRepository, times(1)).findById(99L);
    }

    @Test
    void findAll_ShouldReturnListOfClients() {
        validClient.setIdClient(1L);
        when(clientRepository.findAll()).thenReturn(List.of(validClient));

        List<Client> list = clientService.findAll();

        assertNotNull(list);
        assertEquals(1, list.size());
        verify(clientRepository, times(1)).findAll();
    }

    @Test
    void update_WhenValidAndExists_ShouldUpdateFieldsAndSave() {
        Client existing = new Client();
        existing.setIdClient(1L);
        existing.setNom("Ancien");
        existing.setPrenom("Nom");
        existing.setEmail("ancien@test.com");
        existing.setTelephone("20000000");
        existing.setNumPermis("B-000000");
        existing.setDateInscription(LocalDate.of(2024, 1, 1));

        when(clientRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Client updated = clientService.update(1L, validClient);

        assertNotNull(updated);
        assertEquals("Ben Salah", existing.getNom());
        assertEquals("ahmed.bensalah@email.com", existing.getEmail());
        verify(clientRepository, times(1)).save(existing);
    }

    @Test
    void update_WhenInvalidClient_ShouldThrowIllegalArgumentException() {
        Client existing = new Client();
        existing.setIdClient(1L);
        when(clientRepository.findById(1L)).thenReturn(Optional.of(existing));

        validClient.setEmail("");

        assertThrows(IllegalArgumentException.class, () -> clientService.update(1L, validClient));
        verify(clientRepository, never()).save(existing);
    }

    @Test
    void deleteById_WhenClientExists_ShouldCallRepositoryDelete() {
        when(clientRepository.existsById(1L)).thenReturn(true);

        clientService.deleteById(1L);

        verify(clientRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteById_WhenClientDoesNotExist_ShouldThrowResourceNotFoundException() {
        when(clientRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> clientService.deleteById(99L));
        verify(clientRepository, never()).deleteById(99L);
    }

    @Test
    void desaffecte_ShouldReturnNull() {
        assertNull(clientService.desaffecte(1L, 2L));
    }
}
