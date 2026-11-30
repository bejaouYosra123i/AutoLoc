package tn.esprit.autoloc.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IAgenceSimulationService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.controller.AgenceController;
import tn.esprit.autoloc.web.controller.VehiculeController;
import tn.esprit.autoloc.web.mapper.AgenceMapper;
import tn.esprit.autoloc.web.mapper.EquipementMapper;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ControllerValidationTest {

    private MockMvc mockMvc;

    @Mock
    private IAgenceService agenceService;
    @Mock
    private IVehiculeRepository vehiculeRepository;
    @Mock
    private IAgenceSimulationService simulationService;
    @Mock
    private IVehiculeService vehiculeService;
    @Mock
    private IReservationRepository reservationRepository;

    @BeforeEach
    void setUp() {
        AgenceMapper agenceMapper = Mappers.getMapper(AgenceMapper.class);
        VehiculeMapper vehiculeMapper = Mappers.getMapper(VehiculeMapper.class);
        EquipementMapper equipementMapper = Mappers.getMapper(EquipementMapper.class);

        AgenceController agenceController = new AgenceController(
                agenceService, vehiculeRepository, simulationService, agenceMapper);
        VehiculeController vehiculeController = new VehiculeController(
                vehiculeService, agenceService, reservationRepository, vehiculeMapper, equipementMapper);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(agenceController, vehiculeController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void getAgences_ShouldReturnAgenceDTOList() throws Exception {
        Agence agence = new Agence();
        agence.setIdAgence(1L);
        agence.setNom("AutoLoc Tunis");
        agence.setVille("Tunis");
        agence.setAdresse("Avenue Habib Bourguiba");
        agence.setTelephone("+216 71 000 000");
        agence.setEffectif(5);

        when(agenceService.findAll()).thenReturn(List.of(agence));

        mockMvc.perform(get("/agences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idAgence").value(1))
                .andExpect(jsonPath("$[0].nom").value("AutoLoc Tunis"))
                .andExpect(jsonPath("$[0].ville").value("Tunis"));
    }

    @Test
    void createVehicule_WhenImmatriculationBlank_ShouldReturn400WithValidationErrors() throws Exception {
        String invalidJson = """
                {
                  "immatriculation": "",
                  "marque": "Renault",
                  "modele": "Clio",
                  "categorie": "CITADINE",
                  "tarifJournalier": 80.00,
                  "statut": "DISPONIBLE"
                }
                """;

        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Erreurs de validation des données"))
                .andExpect(jsonPath("$.errors.immatriculation").exists());
    }

    @Test
    void updateVehicule_WhenInvalidFields_ShouldReturn400WithValidationErrors() throws Exception {
        String invalidJson = """
                {
                  "immatriculation": "A",
                  "marque": "",
                  "modele": "Clio",
                  "categorie": "CITADINE",
                  "tarifJournalier": 0,
                  "statut": "DISPONIBLE"
                }
                """;

        mockMvc.perform(put("/vehicules/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.immatriculation").value("L'immatriculation doit contenir entre 2 et 20 caractères"))
                .andExpect(jsonPath("$.errors.marque").value("La marque est obligatoire"))
                .andExpect(jsonPath("$.errors.tarifJournalier").value("Le tarif journalier doit être supérieur à 0"));
    }

    @Test
    void createVehicule_WhenValid_ShouldReturn201() throws Exception {
        Vehicule saved = new Vehicule();
        saved.setIdVehicule(10L);
        saved.setImmatriculation("123-TUN-456");
        saved.setMarque("Renault");
        saved.setModele("Clio");
        saved.setCategorie(CategorieVehicule.CITADINE);
        saved.setTarifJournalier(new BigDecimal("80.00"));
        saved.setStatut(StatutVehicule.DISPONIBLE);

        when(vehiculeService.create(any(Vehicule.class))).thenReturn(saved);

        String validJson = """
                {
                  "immatriculation": "123-TUN-456",
                  "marque": "Renault",
                  "modele": "Clio",
                  "categorie": "CITADINE",
                  "tarifJournalier": 80.00,
                  "statut": "DISPONIBLE"
                }
                """;

        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idVehicule").value(10))
                .andExpect(jsonPath("$.immatriculation").value("123-TUN-456"));
    }
}
