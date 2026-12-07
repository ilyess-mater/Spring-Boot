package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Contrat;

import java.util.List;

public interface ContratRepository extends JpaRepository<Contrat, Long> {

    // ---------------------------------------------------------------------
    // Atelier 6 - Keyword : liste des contrats d'un client (nom + prénom)
    // ---------------------------------------------------------------------
    List<Contrat> findByClientNomAndClientPrenom(String nom, String prenom);
}
