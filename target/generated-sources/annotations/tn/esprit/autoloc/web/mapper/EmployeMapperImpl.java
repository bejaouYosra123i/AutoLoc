package tn.esprit.autoloc.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.EmployeDTO;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-30T23:38:08+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class EmployeMapperImpl implements EmployeMapper {

    @Override
    public EmployeDTO toDto(Employe employe) {
        if ( employe == null ) {
            return null;
        }

        EmployeDTO.EmployeDTOBuilder employeDTO = EmployeDTO.builder();

        employeDTO.agenceId( employeAgenceIdAgence( employe ) );
        employeDTO.idEmploye( employe.getIdEmploye() );
        employeDTO.nom( employe.getNom() );
        employeDTO.prenom( employe.getPrenom() );
        employeDTO.role( employe.getRole() );

        return employeDTO.build();
    }

    @Override
    public Employe toEntity(EmployeDTO employeDTO) {
        if ( employeDTO == null ) {
            return null;
        }

        Employe employe = new Employe();

        employe.setIdEmploye( employeDTO.getIdEmploye() );
        employe.setNom( employeDTO.getNom() );
        employe.setPrenom( employeDTO.getPrenom() );
        employe.setRole( employeDTO.getRole() );

        return employe;
    }

    @Override
    public List<EmployeDTO> toDtoList(List<Employe> employes) {
        if ( employes == null ) {
            return null;
        }

        List<EmployeDTO> list = new ArrayList<EmployeDTO>( employes.size() );
        for ( Employe employe : employes ) {
            list.add( toDto( employe ) );
        }

        return list;
    }

    private Long employeAgenceIdAgence(Employe employe) {
        Agence agence = employe.getAgence();
        if ( agence == null ) {
            return null;
        }
        return agence.getIdAgence();
    }
}
