package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ReservationDTO;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReservationMapper {

    @Mapping(source = "vehicule.idVehicule", target = "vehiculeId")
    @Mapping(source = "client.idClient", target = "clientId")
    @Mapping(source = "contrat.idContrat", target = "contratId")
    ReservationDTO toDto(Reservation reservation);

    @Mapping(target = "vehicule", ignore = true)
    @Mapping(target = "client", ignore = true)
    @Mapping(target = "contrat", ignore = true)
    Reservation toEntity(ReservationDTO reservationDTO);

    List<ReservationDTO> toDtoList(List<Reservation> reservations);
}
