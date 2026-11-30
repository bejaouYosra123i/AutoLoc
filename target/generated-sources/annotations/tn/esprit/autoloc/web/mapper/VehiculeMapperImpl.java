package tn.esprit.autoloc.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-30T23:38:08+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class VehiculeMapperImpl implements VehiculeMapper {

    @Override
    public VehiculeDTO toDto(Vehicule vehicule) {
        if ( vehicule == null ) {
            return null;
        }

        VehiculeDTO.VehiculeDTOBuilder vehiculeDTO = VehiculeDTO.builder();

        vehiculeDTO.agenceId( vehiculeAgenceIdAgence( vehicule ) );
        vehiculeDTO.idVehicule( vehicule.getIdVehicule() );
        vehiculeDTO.immatriculation( vehicule.getImmatriculation() );
        vehiculeDTO.marque( vehicule.getMarque() );
        vehiculeDTO.modele( vehicule.getModele() );
        vehiculeDTO.categorie( vehicule.getCategorie() );
        vehiculeDTO.tarifJournalier( vehicule.getTarifJournalier() );
        vehiculeDTO.statut( vehicule.getStatut() );

        return vehiculeDTO.build();
    }

    @Override
    public Vehicule toEntity(VehiculeDTO vehiculeDTO) {
        if ( vehiculeDTO == null ) {
            return null;
        }

        Vehicule vehicule = new Vehicule();

        vehicule.setIdVehicule( vehiculeDTO.getIdVehicule() );
        vehicule.setImmatriculation( vehiculeDTO.getImmatriculation() );
        vehicule.setMarque( vehiculeDTO.getMarque() );
        vehicule.setModele( vehiculeDTO.getModele() );
        vehicule.setCategorie( vehiculeDTO.getCategorie() );
        vehicule.setTarifJournalier( vehiculeDTO.getTarifJournalier() );
        vehicule.setStatut( vehiculeDTO.getStatut() );

        return vehicule;
    }

    @Override
    public List<VehiculeDTO> toDtoList(List<Vehicule> vehicules) {
        if ( vehicules == null ) {
            return null;
        }

        List<VehiculeDTO> list = new ArrayList<VehiculeDTO>( vehicules.size() );
        for ( Vehicule vehicule : vehicules ) {
            list.add( toDto( vehicule ) );
        }

        return list;
    }

    private Long vehiculeAgenceIdAgence(Vehicule vehicule) {
        Agence agence = vehicule.getAgence();
        if ( agence == null ) {
            return null;
        }
        return agence.getIdAgence();
    }
}
