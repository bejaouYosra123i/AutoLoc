package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
public class ContratServiceImpl extends GenericServiceImpl<Contrat, Long> implements IContratService {

    private final IContratRepository contratRepository;

    public ContratServiceImpl(IContratRepository repository) {
        super(repository);
        this.contratRepository = repository;
    }

    @Override
    protected String getEntityName() {
        return "Contrat";
    }

    @Override
    protected Long getId(Contrat contrat) {
        return contrat.getIdContrat();
    }

    @Override
    protected void setFields(Contrat source, Contrat target) {
        target.setDateSignature(source.getDateSignature());
        target.setMontantTotal(source.getMontantTotal());
        target.setValide(source.isValide());
    }

    @Override
    public boolean check(Contrat contrat, boolean isNew) {
        return contrat.getDateSignature() != null
                && contrat.getMontantTotal() != null;
    }

    @Override
    public List<Contrat> getContratsAnneeEnCours() {
        int anneeEnCours = LocalDate.now(ZoneId.systemDefault()).getYear();
        LocalDate debut = LocalDate.of(anneeEnCours, 1, 1);
        LocalDate fin = LocalDate.of(anneeEnCours, 12, 31);
        return contratRepository.findByDateSignatureBetween(debut, fin);
    }
}
