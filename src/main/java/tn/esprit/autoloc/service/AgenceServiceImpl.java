package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.DTO.AgenceVehiculeCount;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.exception.MultiplesChoicesException;
import tn.esprit.autoloc.io.AgenceReporterFactory;
import tn.esprit.autoloc.io.IAgenceReporter;
import tn.esprit.autoloc.io.ReportBehavior;
import tn.esprit.autoloc.io.ReportType;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;

@Service
@Primary
public class AgenceServiceImpl extends GenericServiceImpl<Agence, Long>
        implements IAgenceService, IAgenceSimulationService {

    private final IVehiculeService vehiculeService;
    private final IEmployeService employeService;

    public AgenceServiceImpl(IAgenceRepository repository,
                             IVehiculeService vehiculeService,
                             IEmployeService employeService) {
        super(repository);
        this.vehiculeService = vehiculeService;
        this.employeService = employeService;
    }

    private IAgenceRepository getRepository() {
        return (IAgenceRepository) repository;
    }

    @Override
    protected String getEntityName() {
        return "Agence";
    }

    @Override
    protected Long getId(Agence agence) {
        return agence.getIdAgence();
    }

    @Override
    protected void setFields(Agence source, Agence target) {
        target.setNom(source.getNom());
        target.setAdresse(source.getAdresse());
        target.setTelephone(source.getTelephone());
        target.setVille(source.getVille());
    }

    @Override
    public boolean check(Agence agence, boolean isNew) {
        return Utils.isNotEmpty(agence.getNom())
                && Utils.isNotEmpty(agence.getTelephone())
                && Utils.isNotEmpty(agence.getVille());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasVehicules(Long id) {
        return !findById(id).getVehicules().isEmpty();
    }

    @Override
    @Transactional(readOnly = true)
    @ReportBehavior(type = ReportType.HYBRID)
    public String simuler(Agence agence, int nbJours, VehiculeOffre offre) {
        IAgenceReporter rapport = AgenceReporterFactory.createReport(this);

        rapport.putHeader("id : " + agence.getIdAgence()
                + " | nom : " + agence.getNom()
                + " | tel : " + agence.getTelephone());

        double total = 0;
        for (Vehicule vehicule : agence.getVehicules()) {
            total += vehiculeService.calculTarif(vehicule, nbJours, offre);
        }
        rapport.putTarif(" | total : " + total);

        return rapport.getString();
    }

    @Override
    @Transactional
    public Agence updateAvecEmployes(Long id, Agence agence) {
        // 1. mettre à jour l'agence d'abord
        Agence saved = update(id, agence);

        // 2. insérer les employés avec le service des employés
        for (Employe employe : agence.getEmployes()) {
            saved.addEmploye(employe);          // relie les deux côtés
            employeService.create(employe);
        }

        // 3. effectif = taille de la liste reçue
        saved.setEffectif(agence.getEmployes().size());
        return repository.save(saved);
    }

    @Override
    public Agence findByNom(String nom) {
        var list = getRepository().findByNom(nom);
        if (list.isEmpty()) {
            throw new ResourceNotFoundException(getEntityName(), "Nom", nom);
        }

        if (list.size() > 1) {
            throw new MultiplesChoicesException(getEntityName(), "Nom", nom);
        }

        return list.get(0);
    }

    @Override
    public List<Agence> findByAdresseContainingIgnoreCase(String adresse) {
        return getRepository().findByAdresseContainingIgnoreCase(adresse);
    }

    @Override
    public List<AgenceVehiculeCount> getAgencesWithVehiculeCount() {
        return getRepository().countVehiculesByAgence();
    }

    @Override
    @ReportBehavior(type = ReportType.LOGGER)
    @Scheduled(fixedRate = 15000)
    public void checkEffectif() {
        IAgenceReporter reporter = AgenceReporterFactory.createReport(this);
        reporter.putHeader("La verification de l'effectif est en cours ... ");

        List<AgenceVehiculeCount> agences = getRepository().findAgencesWithEmployeCount();
        for (AgenceVehiculeCount agence : agences) {
            long nbEmployes = agence.nbEmployes() != null ? agence.nbEmployes() : 0L;
            if (agence.effectif() != nbEmployes) {
                reporter.putEffectif("Incohérence pour l'agence " + agence.agence()
                        + " : effectif=" + agence.effectif()
                        + ", nbEmployes=" + nbEmployes);
            }
        }
    }

}
