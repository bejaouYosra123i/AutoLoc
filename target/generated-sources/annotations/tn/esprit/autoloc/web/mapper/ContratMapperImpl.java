package tn.esprit.autoloc.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.web.dto.ContratDTO;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-30T23:38:09+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class ContratMapperImpl implements ContratMapper {

    @Override
    public ContratDTO toDto(Contrat contrat) {
        if ( contrat == null ) {
            return null;
        }

        ContratDTO.ContratDTOBuilder contratDTO = ContratDTO.builder();

        contratDTO.idContrat( contrat.getIdContrat() );
        contratDTO.dateSignature( contrat.getDateSignature() );
        contratDTO.montantTotal( contrat.getMontantTotal() );
        contratDTO.valide( contrat.isValide() );

        return contratDTO.build();
    }

    @Override
    public Contrat toEntity(ContratDTO contratDTO) {
        if ( contratDTO == null ) {
            return null;
        }

        Contrat contrat = new Contrat();

        contrat.setIdContrat( contratDTO.getIdContrat() );
        contrat.setDateSignature( contratDTO.getDateSignature() );
        contrat.setMontantTotal( contratDTO.getMontantTotal() );
        contrat.setValide( contratDTO.isValide() );

        return contrat;
    }

    @Override
    public List<ContratDTO> toDtoList(List<Contrat> contrats) {
        if ( contrats == null ) {
            return null;
        }

        List<ContratDTO> list = new ArrayList<ContratDTO>( contrats.size() );
        for ( Contrat contrat : contrats ) {
            list.add( toDto( contrat ) );
        }

        return list;
    }
}
