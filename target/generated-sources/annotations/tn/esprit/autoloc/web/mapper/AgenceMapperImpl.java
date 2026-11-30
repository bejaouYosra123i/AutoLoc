package tn.esprit.autoloc.web.mapper;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.EmployeDTO;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-30T23:38:08+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class AgenceMapperImpl implements AgenceMapper {

    @Autowired
    private EmployeMapper employeMapper;

    @Override
    public AgenceDTO toDto(Agence agence) {
        if ( agence == null ) {
            return null;
        }

        AgenceDTO.AgenceDTOBuilder agenceDTO = AgenceDTO.builder();

        agenceDTO.idAgence( agence.getIdAgence() );
        agenceDTO.effectif( agence.getEffectif() );
        agenceDTO.nom( agence.getNom() );
        agenceDTO.ville( agence.getVille() );
        agenceDTO.adresse( agence.getAdresse() );
        agenceDTO.telephone( agence.getTelephone() );
        agenceDTO.employes( employeSetToEmployeDTOSet( agence.getEmployes() ) );

        return agenceDTO.build();
    }

    @Override
    public Agence toEntity(AgenceDTO agenceDTO) {
        if ( agenceDTO == null ) {
            return null;
        }

        Agence agence = new Agence();

        agence.setIdAgence( agenceDTO.getIdAgence() );
        agence.setEffectif( agenceDTO.getEffectif() );
        agence.setNom( agenceDTO.getNom() );
        agence.setVille( agenceDTO.getVille() );
        agence.setAdresse( agenceDTO.getAdresse() );
        agence.setTelephone( agenceDTO.getTelephone() );
        agence.setEmployes( employeDTOSetToEmployeSet( agenceDTO.getEmployes() ) );

        return agence;
    }

    @Override
    public List<AgenceDTO> toDtoList(List<Agence> agences) {
        if ( agences == null ) {
            return null;
        }

        List<AgenceDTO> list = new ArrayList<AgenceDTO>( agences.size() );
        for ( Agence agence : agences ) {
            list.add( toDto( agence ) );
        }

        return list;
    }

    protected Set<EmployeDTO> employeSetToEmployeDTOSet(Set<Employe> set) {
        if ( set == null ) {
            return null;
        }

        Set<EmployeDTO> set1 = new LinkedHashSet<EmployeDTO>( Math.max( (int) ( set.size() / .75f ) + 1, 16 ) );
        for ( Employe employe : set ) {
            set1.add( employeMapper.toDto( employe ) );
        }

        return set1;
    }

    protected Set<Employe> employeDTOSetToEmployeSet(Set<EmployeDTO> set) {
        if ( set == null ) {
            return null;
        }

        Set<Employe> set1 = new LinkedHashSet<Employe>( Math.max( (int) ( set.size() / .75f ) + 1, 16 ) );
        for ( EmployeDTO employeDTO : set ) {
            set1.add( employeMapper.toEntity( employeDTO ) );
        }

        return set1;
    }
}
