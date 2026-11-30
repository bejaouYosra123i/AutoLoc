package tn.esprit.autoloc.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.MaintenanceDTO;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-30T23:38:08+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class MaintenanceMapperImpl implements MaintenanceMapper {

    @Override
    public MaintenanceDTO toDto(Maintenance maintenance) {
        if ( maintenance == null ) {
            return null;
        }

        MaintenanceDTO.MaintenanceDTOBuilder maintenanceDTO = MaintenanceDTO.builder();

        maintenanceDTO.vehiculeId( maintenanceVehiculeIdVehicule( maintenance ) );
        maintenanceDTO.idMaintenance( maintenance.getIdMaintenance() );
        maintenanceDTO.dateDebut( maintenance.getDateDebut() );
        maintenanceDTO.dateFin( maintenance.getDateFin() );
        maintenanceDTO.description( maintenance.getDescription() );

        return maintenanceDTO.build();
    }

    @Override
    public Maintenance toEntity(MaintenanceDTO maintenanceDTO) {
        if ( maintenanceDTO == null ) {
            return null;
        }

        Maintenance maintenance = new Maintenance();

        maintenance.setIdMaintenance( maintenanceDTO.getIdMaintenance() );
        maintenance.setDateDebut( maintenanceDTO.getDateDebut() );
        maintenance.setDateFin( maintenanceDTO.getDateFin() );
        maintenance.setDescription( maintenanceDTO.getDescription() );

        return maintenance;
    }

    @Override
    public List<MaintenanceDTO> toDtoList(List<Maintenance> maintenances) {
        if ( maintenances == null ) {
            return null;
        }

        List<MaintenanceDTO> list = new ArrayList<MaintenanceDTO>( maintenances.size() );
        for ( Maintenance maintenance : maintenances ) {
            list.add( toDto( maintenance ) );
        }

        return list;
    }

    private Long maintenanceVehiculeIdVehicule(Maintenance maintenance) {
        Vehicule vehicule = maintenance.getVehicule();
        if ( vehicule == null ) {
            return null;
        }
        return vehicule.getIdVehicule();
    }
}
