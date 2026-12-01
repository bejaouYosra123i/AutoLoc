package tn.esprit.autoloc.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementDTO;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-01T15:05:53+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class PaiementMapperImpl implements PaiementMapper {

    @Override
    public PaiementDTO toDto(Paiement paiement) {
        if ( paiement == null ) {
            return null;
        }

        PaiementDTO.PaiementDTOBuilder paiementDTO = PaiementDTO.builder();

        paiementDTO.contratId( paiementContratIdContrat( paiement ) );
        paiementDTO.idPaiement( paiement.getIdPaiement() );
        paiementDTO.montant( paiement.getMontant() );
        paiementDTO.datePaiement( paiement.getDatePaiement() );
        paiementDTO.modePaiement( paiement.getModePaiement() );

        return paiementDTO.build();
    }

    @Override
    public Paiement toEntity(PaiementDTO paiementDTO) {
        if ( paiementDTO == null ) {
            return null;
        }

        Paiement paiement = new Paiement();

        paiement.setIdPaiement( paiementDTO.getIdPaiement() );
        paiement.setMontant( paiementDTO.getMontant() );
        paiement.setDatePaiement( paiementDTO.getDatePaiement() );
        paiement.setModePaiement( paiementDTO.getModePaiement() );

        return paiement;
    }

    @Override
    public List<PaiementDTO> toDtoList(List<Paiement> paiements) {
        if ( paiements == null ) {
            return null;
        }

        List<PaiementDTO> list = new ArrayList<PaiementDTO>( paiements.size() );
        for ( Paiement paiement : paiements ) {
            list.add( toDto( paiement ) );
        }

        return list;
    }

    private Long paiementContratIdContrat(Paiement paiement) {
        Contrat contrat = paiement.getContrat();
        if ( contrat == null ) {
            return null;
        }
        return contrat.getIdContrat();
    }
}
