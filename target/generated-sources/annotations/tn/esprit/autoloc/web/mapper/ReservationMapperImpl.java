package tn.esprit.autoloc.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.ReservationDTO;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-30T23:38:09+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class ReservationMapperImpl implements ReservationMapper {

    @Override
    public ReservationDTO toDto(Reservation reservation) {
        if ( reservation == null ) {
            return null;
        }

        ReservationDTO.ReservationDTOBuilder reservationDTO = ReservationDTO.builder();

        reservationDTO.vehiculeId( reservationVehiculeIdVehicule( reservation ) );
        reservationDTO.clientId( reservationClientIdClient( reservation ) );
        reservationDTO.contratId( reservationContratIdContrat( reservation ) );
        reservationDTO.idReservation( reservation.getIdReservation() );
        reservationDTO.dateDebut( reservation.getDateDebut() );
        reservationDTO.dateFin( reservation.getDateFin() );
        reservationDTO.statut( reservation.getStatut() );

        return reservationDTO.build();
    }

    @Override
    public Reservation toEntity(ReservationDTO reservationDTO) {
        if ( reservationDTO == null ) {
            return null;
        }

        Reservation reservation = new Reservation();

        reservation.setIdReservation( reservationDTO.getIdReservation() );
        reservation.setDateDebut( reservationDTO.getDateDebut() );
        reservation.setDateFin( reservationDTO.getDateFin() );
        reservation.setStatut( reservationDTO.getStatut() );

        return reservation;
    }

    @Override
    public List<ReservationDTO> toDtoList(List<Reservation> reservations) {
        if ( reservations == null ) {
            return null;
        }

        List<ReservationDTO> list = new ArrayList<ReservationDTO>( reservations.size() );
        for ( Reservation reservation : reservations ) {
            list.add( toDto( reservation ) );
        }

        return list;
    }

    private Long reservationVehiculeIdVehicule(Reservation reservation) {
        Vehicule vehicule = reservation.getVehicule();
        if ( vehicule == null ) {
            return null;
        }
        return vehicule.getIdVehicule();
    }

    private Long reservationClientIdClient(Reservation reservation) {
        Client client = reservation.getClient();
        if ( client == null ) {
            return null;
        }
        return client.getIdClient();
    }

    private Long reservationContratIdContrat(Reservation reservation) {
        Contrat contrat = reservation.getContrat();
        if ( contrat == null ) {
            return null;
        }
        return contrat.getIdContrat();
    }
}
