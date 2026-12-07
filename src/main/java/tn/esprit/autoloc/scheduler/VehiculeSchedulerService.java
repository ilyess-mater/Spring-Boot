package tn.esprit.autoloc.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.ReservationRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Atelier 8 - Scheduler.
 * <p>
 * Chaque jour à 01h00, clôture les locations arrivées à leur date de fin :
 * la réservation passe au statut {@link StatutReservation#TERMINEE} et le
 * véhicule redevient {@link StatutVehicule#DISPONIBLE}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VehiculeSchedulerService {

    private final ReservationRepository reservationRepository;
    private final VehiculeRepository vehiculeRepository;

    /**
     * Exécution tous les jours à 01h00.
     * La valeur reste surchargeable via la propriété {@code autoloc.scheduler.vehicule.cron}.
     */
    @Scheduled(cron = "${autoloc.scheduler.vehicule.cron:0 0 1 * * *}")
    @Transactional
    public void cloturerLocationsTerminees() {
        LocalDate aujourdhui = LocalDate.now();
        List<Reservation> locationsTerminees = reservationRepository
                .findByDateFinLessThanEqualAndStatutNotIn(
                        aujourdhui,
                        List.of(StatutReservation.TERMINEE, StatutReservation.ANNULEE));

        if (locationsTerminees.isEmpty()) {
            log.info("[Scheduler 01h00] Aucune location à clôturer");
            return;
        }

        for (Reservation reservation : locationsTerminees) {
            reservation.setStatut(StatutReservation.TERMINEE);
            reservationRepository.save(reservation);

            Vehicule vehicule = reservation.getVehicule();
            if (vehicule != null) {
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
                vehiculeRepository.save(vehicule);
                log.info("[Scheduler 01h00] Location {} clôturée : véhicule {} remis à DISPONIBLE",
                        reservation.getIdReservation(), vehicule.getImmatriculation());
            } else {
                log.info("[Scheduler 01h00] Location {} clôturée (aucun véhicule associé)",
                        reservation.getIdReservation());
            }
        }

        log.info("[Scheduler 01h00] {} location(s) clôturée(s)", locationsTerminees.size());
    }
}
