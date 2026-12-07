package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Reservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // ---------------------------------------------------------------------
    // Atelier 6 - Keyword : réservations d'un client pour un véhicule dont la
    // date de fin est comprise entre deux dates, ordonnées par date de fin
    // décroissante
    // ---------------------------------------------------------------------
    List<Reservation> findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long idClient, Long idVehicule, LocalDate dateDebut, LocalDate dateFin);

    // Utilisé par affecterContratAReservation : retrouve la réservation par ses dates
    Optional<Reservation> findFirstByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);
}
