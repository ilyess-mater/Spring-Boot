package tn.esprit.autoloc.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.TopClientResponse;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    // Utilisé par affecterReservationAClient (Atelier 7)
    Optional<Client> findFirstByNomAndPrenom(String nom, String prenom);

    // ---------------------------------------------------------------------
    // Atelier 7 - JPQL : top 5 des clients par nombre de réservations
    // (le Pageable limite le résultat à 5)
    // ---------------------------------------------------------------------
    @Query("""
            select new tn.esprit.autoloc.dto.TopClientResponse(c.idClient, c.nom, c.prenom, count(r))
            from Client c
            left join c.reservations r
            group by c.idClient, c.nom, c.prenom
            order by count(r) desc
            """)
    List<TopClientResponse> findTopClientsParReservations(Pageable pageable);
}
