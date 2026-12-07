package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.dto.ChiffreAffairesResponse;

import java.time.LocalDate;
import java.util.List;

public interface ContratRepository extends JpaRepository<Contrat, Long> {

    // ---------------------------------------------------------------------
    // Atelier 6 - Keyword : liste des contrats d'un client (nom + prénom)
    // ---------------------------------------------------------------------
    List<Contrat> findByClientNomAndClientPrenom(String nom, String prenom);

    // ---------------------------------------------------------------------
    // Atelier 7 - JPQL : contrats arrivant à échéance sous N heures
    // (l'échéance d'un contrat = date de fin de sa réservation)
    // ---------------------------------------------------------------------
    @Query("""
            select c from Contrat c
            where c.reservation is not null
              and c.reservation.dateFin between :debut and :fin
            order by c.reservation.dateFin
            """)
    List<Contrat> findContratsArrivantAecheance(@Param("debut") LocalDate debut,
                                                @Param("fin") LocalDate fin);

    // ---------------------------------------------------------------------
    // Atelier 7 - JPQL : chiffre d'affaires (somme des montants de contrats)
    // par agence
    // ---------------------------------------------------------------------
    @Query("""
            select new tn.esprit.autoloc.dto.ChiffreAffairesResponse(a.nom, sum(c.montantTotal))
            from Contrat c
            join c.reservation r
            join r.vehicule v
            join v.agence a
            group by a.idAgence, a.nom
            order by a.nom
            """)
    List<ChiffreAffairesResponse> chiffreAffairesParAgence();
}
