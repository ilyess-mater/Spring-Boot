package tn.esprit.autoloc.service;

import tn.esprit.autoloc.dto.ReservationRequest;
import tn.esprit.autoloc.dto.ReservationResponse;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;

import java.time.LocalDate;
import java.util.List;

public interface IReservationService {
    List<ReservationResponse> retrieveAllReservations();
    ReservationResponse addReservation(ReservationRequest r);
    ReservationResponse updateReservation(Long idReservation, ReservationRequest r);
    ReservationResponse retrieveReservation(Long idReservation);
    void removeReservation(Long idReservation);
    List<ReservationResponse> addReservations(List<ReservationRequest> reservations);

    // Atelier 6 - Keyword : réservations d'un client pour un véhicule entre deux dates
    List<ReservationResponse> rechercherReservations(Long idClient, Long idVehicule,
                                                     LocalDate dateDebut, LocalDate dateFin);

    // Atelier 7 - JPA Affectations
    ReservationResponse affecterReservationAClient(Long idReservation, String nom, String prenom);

    ReservationResponse creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO);
}
