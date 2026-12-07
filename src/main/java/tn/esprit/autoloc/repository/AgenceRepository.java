package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Agence;

import java.math.BigDecimal;
import java.util.List;

public interface AgenceRepository extends JpaRepository<Agence, Long> {

    // ---------------------------------------------------------------------
    // Atelier 6 - Keyword : agences ayant un contrat d'un montant
    // supérieur au montant envoyé en paramètre
    // (Agence -> véhicules -> réservations -> contrat.montantTotal)
    // ---------------------------------------------------------------------
    List<Agence> findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(BigDecimal montant);
}
