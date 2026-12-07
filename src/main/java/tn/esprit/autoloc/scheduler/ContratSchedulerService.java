package tn.esprit.autoloc.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.dto.ContratResponse;
import tn.esprit.autoloc.service.IContratService;

import java.util.List;

/**
 * Atelier 8 - Scheduler.
 * <p>
 * Tous les jours à 07h00, identifie les contrats qui arrivent à échéance
 * dans les 48 prochaines heures et les trace dans les logs.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ContratSchedulerService {

    /** Nombre d'heures avant l'échéance d'un contrat. */
    private static final int HEURES_AVANT_ECHEANCE = 48;

    private final IContratService contratService;

    /**
     * Exécution tous les jours à 07h00 (cron : seconde minute heure jour mois jour-semaine).
     * La valeur reste surchargeable via la propriété {@code autoloc.scheduler.contrat.cron}.
     */
    @Scheduled(cron = "${autoloc.scheduler.contrat.cron:0 0 7 * * *}")
    public void identifierContratsArrivantAecheance() {
        log.info("[Scheduler 07h00] Recherche des contrats arrivant à échéance sous {} heures",
                HEURES_AVANT_ECHEANCE);
        List<ContratResponse> contrats = contratService.retrieveContratsArrivantAecheance(HEURES_AVANT_ECHEANCE);
        if (contrats.isEmpty()) {
            log.info("[Scheduler 07h00] Aucun contrat n'arrive à échéance dans les {} prochaines heures",
                    HEURES_AVANT_ECHEANCE);
            return;
        }
        contrats.forEach(contrat -> log.warn(
                "[Scheduler 07h00] Contrat {} (client {}, réservation {}) arrive à échéance",
                contrat.getIdContrat(), contrat.getIdClient(), contrat.getIdReservation()));
        log.info("[Scheduler 07h00] {} contrat(s) arrivent à échéance sous {} heures",
                contrats.size(), HEURES_AVANT_ECHEANCE);
    }
}
