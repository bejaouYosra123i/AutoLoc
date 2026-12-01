package tn.esprit.autoloc.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.web.dto.EquipementDTO;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-01T15:05:54+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class EquipementMapperImpl implements EquipementMapper {

    @Override
    public EquipementDTO toDto(Equipement equipement) {
        if ( equipement == null ) {
            return null;
        }

        EquipementDTO.EquipementDTOBuilder equipementDTO = EquipementDTO.builder();

        equipementDTO.idEquipement( equipement.getIdEquipement() );
        equipementDTO.libelle( equipement.getLibelle() );

        return equipementDTO.build();
    }

    @Override
    public Equipement toEntity(EquipementDTO equipementDTO) {
        if ( equipementDTO == null ) {
            return null;
        }

        Equipement equipement = new Equipement();

        equipement.setIdEquipement( equipementDTO.getIdEquipement() );
        equipement.setLibelle( equipementDTO.getLibelle() );

        return equipement;
    }

    @Override
    public List<EquipementDTO> toDtoList(List<Equipement> equipements) {
        if ( equipements == null ) {
            return null;
        }

        List<EquipementDTO> list = new ArrayList<EquipementDTO>( equipements.size() );
        for ( Equipement equipement : equipements ) {
            list.add( toDto( equipement ) );
        }

        return list;
    }
}
