package tn.esprit.autoloc.service;

import tn.esprit.autoloc.dto.ContratRequest;
import tn.esprit.autoloc.dto.ContratResponse;

import java.time.LocalDate;
import java.util.List;

public interface IContratService {
    List<ContratResponse> retrieveAllContrats();
    ContratResponse addContrat(ContratRequest c);
    ContratResponse updateContrat(Long idContrat, ContratRequest c);
    ContratResponse retrieveContrat(Long idContrat);
    void removeContrat(Long idContrat);
    List<ContratResponse> addContrats(List<ContratRequest> contrats);

    // Atelier 6 - Keyword : contrats d'un client (nom + prénom)
    List<ContratResponse> retrieveContratsByClient(String nom, String prenom);

    // Atelier 7 - JPA Affectations
    ContratResponse affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);

    // Atelier 7 - JPQL : contrats arrivant à échéance sous N heures
    List<ContratResponse> retrieveContratsArrivantAecheance(int heures);
}
