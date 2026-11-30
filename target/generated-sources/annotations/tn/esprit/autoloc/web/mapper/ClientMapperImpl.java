package tn.esprit.autoloc.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientDTO;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-30T23:38:09+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class ClientMapperImpl implements ClientMapper {

    @Override
    public ClientDTO toDto(Client client) {
        if ( client == null ) {
            return null;
        }

        ClientDTO.ClientDTOBuilder clientDTO = ClientDTO.builder();

        clientDTO.idClient( client.getIdClient() );
        clientDTO.nom( client.getNom() );
        clientDTO.prenom( client.getPrenom() );
        clientDTO.email( client.getEmail() );
        clientDTO.telephone( client.getTelephone() );
        clientDTO.numPermis( client.getNumPermis() );
        clientDTO.dateInscription( client.getDateInscription() );

        return clientDTO.build();
    }

    @Override
    public Client toEntity(ClientDTO clientDTO) {
        if ( clientDTO == null ) {
            return null;
        }

        Client client = new Client();

        client.setIdClient( clientDTO.getIdClient() );
        client.setNom( clientDTO.getNom() );
        client.setPrenom( clientDTO.getPrenom() );
        client.setEmail( clientDTO.getEmail() );
        client.setTelephone( clientDTO.getTelephone() );
        client.setNumPermis( clientDTO.getNumPermis() );
        client.setDateInscription( clientDTO.getDateInscription() );

        return client;
    }

    @Override
    public List<ClientDTO> toDtoList(List<Client> clients) {
        if ( clients == null ) {
            return null;
        }

        List<ClientDTO> list = new ArrayList<ClientDTO>( clients.size() );
        for ( Client client : clients ) {
            list.add( toDto( client ) );
        }

        return list;
    }
}
